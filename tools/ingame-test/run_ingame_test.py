"""In-game checks of the Curios Fabric port in a real Minecraft 26.2 client (Windows).

Usage: python run_ingame_test.py <work folder> <output folder> [singleplayer|server|all|extra|clicks|clicks-server]

- Build first: gradlew runTestDatagen (test mod data), then gradlew build testModJar (Curios jar in build/libs, test mod jar in build/testmod).
- The work folder becomes an isolated game folder: mods/ holds Fabric API, the Curios release jar
  and the test mod jar (src/test, which carries the scripted checks). Nothing else is installed.
- Client libraries, assets and Java 25 come from the Modrinth App "meta" folder
  (CURIOSTEST_META, default %APPDATA%/ModrinthApp/meta) with a "26.2-<loader>" Fabric version.
- "server" mode also starts a dedicated server (<work folder>/server, same three jars, offline,
  port 25599) from the Minecraft 26.2 server jar Loom extracted (CURIOSTEST_SERVER_JAR).
- "extra" mode (own work folder): vanilla hooks (Fortune, Looting, XP, Mending, Piglins,
  Endermen, powder snow), cosmetic, page and render buttons, JEI and Legendary Tabs. The jars of
  CURIOSTEST_EXTRA_MODS (a folder: JEI, Legendary Tabs) are added, maxSlotsPerPage is 8, and two
  test data packs are written to <output>/packs (cosmetic ring slots, Legendary Tabs tab JSON).
- "clicks" and "clicks-server" modes (own work folder): real mouse input on the Curios screen
  (clicks, drags, double clicks, wheel, buttons), in singleplayer and on a dedicated server, with
  the cosmetic ring slots data pack. CURIOSTEST_CLICK_MODS (a folder) adds its jars on both
  sides (other mods, such as Legendary Survival Overhaul and Legendary Tabs);
  CURIOSTEST_CLICK_ITEM is the curio clicked (an item of the ring slot, default curiostest:ring).
- Hidden game window, no console window, master volume 0. Results: <output>/results-<mode>.txt,
  screenshots, client and server logs.
"""
import glob
import hashlib
import json
import os
import shutil
import subprocess
import sys
import threading
import time
import uuid

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(os.path.dirname(HERE))
WORK = os.path.abspath(sys.argv[1])
OUT = os.path.abspath(sys.argv[2])
MODE = sys.argv[3] if len(sys.argv) > 3 else "all"
PORT = 25599
PLAYER = "CuriosTester"

META = os.environ.get("CURIOSTEST_META") or os.path.join(os.environ["APPDATA"], "ModrinthApp", "meta")
VERSION = os.environ.get("CURIOSTEST_VERSION", "26.2-0.20.1")
SERVER_JAR = os.environ.get("CURIOSTEST_SERVER_JAR") or os.path.join(
    os.path.expanduser("~"), ".gradle", "caches", "fabric-loom", "26.2", "minecraft-extracted_server.jar")
GRADLE_FILES = os.path.join(os.path.expanduser("~"), ".gradle", "caches", "modules-2", "files-2.1")

if not os.path.isdir(os.path.join(META, "versions", VERSION)):
    sys.exit("no version folder " + VERSION + " in " + os.path.join(META, "versions"))
_javas = sorted(glob.glob(os.path.join(META, "java_versions", "*25*", "bin", "java.exe")))
if not _javas:
    sys.exit("no Java 25 in " + os.path.join(META, "java_versions"))
JAVA = _javas[0]


def one(pattern):
    found = sorted(glob.glob(pattern))
    if not found:
        sys.exit("not found: " + pattern)
    return found[-1]


def gradle_property(name):
    with open(os.path.join(ROOT, "gradle.properties"), encoding="utf-8") as f:
        for line in f:
            if line.startswith(name + "="):
                return line.split("=", 1)[1].strip()
    sys.exit("no " + name + " in gradle.properties")


MODS = [
    one(os.path.join(GRADLE_FILES, "net.fabricmc.fabric-api", "fabric-api", gradle_property("fabric_version"), "*",
                     "fabric-api-" + gradle_property("fabric_version") + ".jar")),
    one(os.path.join(ROOT, "build", "libs", "curios-*[0-9].jar")),
    one(os.path.join(ROOT, "build", "testmod", "curiostest-*.jar")),
]


def offline_uuid(name):
    # Same as Java's UUID.nameUUIDFromBytes("OfflinePlayer:" + name), what an offline server uses.
    digest = bytearray(hashlib.md5(("OfflinePlayer:" + name).encode("utf-8")).digest())
    digest[6] = (digest[6] & 0x0F) | 0x30
    digest[8] = (digest[8] & 0x3F) | 0x80
    return str(uuid.UUID(bytes=bytes(digest)))


def rule_allows(rules):
    if not rules:
        return True
    allowed = False
    for rule in rules:
        os_rule = rule.get("os")
        matches = not rule.get("features")
        if os_rule:
            if "name" in os_rule and os_rule["name"] != "windows":
                matches = False
            if "arch" in os_rule and os_rule["arch"] != "x86_64":
                matches = False
        if matches:
            allowed = rule["action"] == "allow"
    return allowed


with open(os.path.join(META, "versions", VERSION, VERSION + ".json"), encoding="utf-8") as f:
    version = json.load(f)

libraries = []
for lib in version["libraries"]:
    if not rule_allows(lib.get("rules")) or lib.get("include_in_classpath") is False:
        continue
    name = lib["name"]
    if "natives-windows-x86" in name or "natives-windows-arm64" in name:
        continue
    if "downloads" in lib and "artifact" in lib["downloads"]:
        path = lib["downloads"]["artifact"]["path"]
    else:
        parts = name.split(":")
        classifier = ("-" + parts[3]) if len(parts) > 3 else ""
        path = "/".join(parts[0].split(".")) + f"/{parts[1]}/{parts[2]}/{parts[1]}-{parts[2]}{classifier}.jar"
    full = os.path.join(META, "libraries", path.replace("/", os.sep))
    if os.path.exists(full) and full not in libraries:
        libraries.append(full)
    elif not os.path.exists(full):
        print("missing library", full)

natives = os.path.join(META, "natives", VERSION)
os.makedirs(natives, exist_ok=True)
os.makedirs(OUT, exist_ok=True)


def install_mods(game_dir, extra=False, clicks=False):
    mods = os.path.join(game_dir, "mods")
    shutil.rmtree(mods, ignore_errors=True)
    os.makedirs(mods)
    jars = list(MODS)
    if extra:
        folder = os.environ.get("CURIOSTEST_EXTRA_MODS")
        if not folder:
            sys.exit("extra mode needs CURIOSTEST_EXTRA_MODS (folder with the JEI and Legendary Tabs jars)")
        jars += sorted(glob.glob(os.path.join(folder, "*.jar")))
    if clicks and os.environ.get("CURIOSTEST_CLICK_MODS"):
        jars += sorted(glob.glob(os.path.join(os.environ["CURIOSTEST_CLICK_MODS"], "*.jar")))
    for jar in jars:
        shutil.copy2(jar, mods)


# Test data packs of the extra mode, installed in the world by the driver.
PACKS = {
    "curiostest_extra": {
        "data/curiostest_extra/curios/slots/ring.json": {"add_cosmetic": True},
    },
    # Legendary Tabs: declares the Curios screen so the tabs are placed on it (disabled tab:
    # it adds no tab of its own).
    "lt_curios_screen": {
        "data/modpack/tabs/curios_screen.json": {
            "id": "curios_screen",
            "enabled": False,
            "icon": {"type": "texture", "texture": "legendarytabs:textures/gui/inventory.png", "u": 0, "v": 0},
            "screen_open_action": {"type": "key_press", "key_binding": "key.curios.open.desc",
                                   "close_screen_first": True},
            "tooltip": "key.curios.open.desc",
            "required_mods": ["curios"],
            "screen_sizes": {
                "top.theillusivec4.curios.client.screen.CuriosScreen": {"width": 176, "height": 166, "priority": 10},
            },
        },
    },
}


def write_packs(folder):
    for name, files in PACKS.items():
        root = os.path.join(folder, name)
        shutil.rmtree(root, ignore_errors=True)
        files = dict(files)
        files["pack.mcmeta"] = {"pack": {"description": name, "min_format": 107, "max_format": 107}}
        for path, content in files.items():
            full = os.path.join(root, path.replace("/", os.sep))
            os.makedirs(os.path.dirname(full), exist_ok=True)
            with open(full, "w", encoding="utf-8") as f:
                json.dump(content, f, indent=2)


def run_client(mode):
    install_mods(WORK, mode == "extra", mode.startswith("clicks"))
    if mode == "extra":
        os.makedirs(os.path.join(WORK, "defaultconfigs"), exist_ok=True)
        with open(os.path.join(WORK, "defaultconfigs", "curios-server.toml"), "w", encoding="utf-8") as f:
            f.write("[menu]\nmaxSlotsPerPage = 8\n")
    if mode in ("extra", "clicks"):
        write_packs(os.path.join(OUT, "packs"))
    jvm = [
        "-Xmx2G", "-XX:ActiveProcessorCount=2",
        "--sun-misc-unsafe-memory-access=allow",
        "--enable-native-access=ALL-UNNAMED",
        "-Djava.library.path=" + os.path.join(natives, "java"),
        "-Djna.tmpdir=" + os.path.join(natives, "jna"),
        "-Dorg.lwjgl.system.SharedLibraryExtractPath=" + os.path.join(natives, "lwjgl"),
        "-Dio.netty.native.workdir=" + os.path.join(natives, "netty"),
        "-Dminecraft.launcher.brand=curiostest",
        "-Dminecraft.launcher.version=1",
        "-Dlog4j.configurationFile=" + os.path.join(META, "log_configs", "client-1.21.2.xml"),
        "-Dcuriostest.ingame=true",
        "-Dcuriostest.hidden=true",
        "-Dcuriostest.mode=" + mode,
        "-Dcuriostest.server=localhost:" + str(PORT),
        "-Dcuriostest.out=" + OUT,
        "-Dcuriostest.packs=" + os.path.join(OUT, "packs"),
        "-Dcuriostest.clickitem=" + os.environ.get("CURIOSTEST_CLICK_ITEM", "curiostest:ring"),
        "-cp", os.pathsep.join(libraries + [os.path.join(META, "versions", VERSION, VERSION + ".jar")]),
    ]
    game = [
        "--username", PLAYER, "--version", VERSION, "--gameDir", WORK,
        "--assetsDir", os.path.join(META, "assets"), "--assetIndex", version["assetIndex"]["id"],
        "--uuid", offline_uuid(PLAYER).replace("-", ""), "--accessToken", "0", "--userType", "legacy",
        "--versionType", "release", "--width", "1600", "--height", "900",
    ]
    start = time.time()
    with open(os.path.join(OUT, "client-" + mode + "-stdout.txt"), "w", encoding="utf-8", errors="replace") as log:
        proc = subprocess.Popen([JAVA] + jvm + [version["mainClass"]] + game, cwd=WORK, stdout=log,
                                stderr=subprocess.STDOUT, creationflags=subprocess.CREATE_NO_WINDOW)
        try:
            code = proc.wait(timeout=1500)
        except subprocess.TimeoutExpired:
            proc.kill()
            code = "timeout"
    print("client", mode, "exit", code, "after", int(time.time() - start), "s")
    latest = os.path.join(WORK, "logs", "latest.log")
    if os.path.exists(latest):
        shutil.copy2(latest, os.path.join(OUT, "client-" + mode + ".log"))


def run_server_and_client(client_mode="server"):
    clicks = client_mode == "clicks-server"
    server_dir = os.path.join(WORK, "server")
    os.makedirs(os.path.join(server_dir, "defaultconfigs"), exist_ok=True)
    install_mods(server_dir, clicks=clicks)
    if clicks:
        # Cosmetic ring slots: the data pack of the world, enabled when the server finds it.
        write_packs(os.path.join(OUT, "packs"))
        target = os.path.join(server_dir, "world", "datapacks", "curiostest_extra")
        shutil.rmtree(target, ignore_errors=True)
        shutil.copytree(os.path.join(OUT, "packs", "curiostest_extra"), target)
    with open(os.path.join(server_dir, "eula.txt"), "w", encoding="utf-8") as f:
        f.write("eula=true\n")
    with open(os.path.join(server_dir, "server.properties"), "w", encoding="utf-8") as f:
        f.write("online-mode=false\nserver-port=%d\nserver-ip=127.0.0.1\nlevel-type=minecraft\\:flat\n"
                "difficulty=peaceful\nspawn-protection=0\nview-distance=4\nsimulation-distance=4\n"
                "level-seed=20261213\nenforce-secure-profile=false\n"
                'generator-settings={"layers":[{"block":"minecraft:bedrock","height":1},'
                '{"block":"minecraft:dirt","height":2},{"block":"minecraft:grass_block","height":1}],'
                '"biome":"minecraft:plains"}\n' % PORT)
    # The test player is an operator (commands of the checks).
    with open(os.path.join(server_dir, "ops.json"), "w", encoding="utf-8") as f:
        json.dump([{"uuid": offline_uuid(PLAYER), "name": PLAYER, "level": 4, "bypassesPlayerLimit": False}], f)
    # Server config template, copied into the world on its first start: checks the server file and
    # its sync to the client (the client default is 48).
    with open(os.path.join(server_dir, "defaultconfigs", "curios-server.toml"), "w", encoding="utf-8") as f:
        f.write("[menu]\nmaxSlotsPerPage = %d\n" % (48 if clicks else 20))
    cp = [p for p in libraries if "lwjgl" not in p] + [SERVER_JAR]
    jvm = ["-Xmx1G", "-XX:ActiveProcessorCount=2", "--sun-misc-unsafe-memory-access=allow",
           "--enable-native-access=ALL-UNNAMED", "-cp", os.pathsep.join(cp)]
    log = open(os.path.join(OUT, "server-stdout.txt"), "w", encoding="utf-8", errors="replace")
    proc = subprocess.Popen([JAVA] + jvm + ["net.fabricmc.loader.impl.launch.knot.KnotServer", "nogui"],
                            cwd=server_dir, stdin=subprocess.PIPE, stdout=subprocess.PIPE,
                            stderr=subprocess.STDOUT, creationflags=subprocess.CREATE_NO_WINDOW,
                            text=True, encoding="utf-8", errors="replace")
    ready = threading.Event()

    def pump():
        for line in proc.stdout:
            log.write(line)
            log.flush()
            if "Done (" in line and "For help" in line:
                ready.set()

    threading.Thread(target=pump, daemon=True).start()
    start = time.time()
    while not ready.is_set() and proc.poll() is None and time.time() - start < 600:
        time.sleep(1)
    if not ready.is_set():
        print("server did not start, exit", proc.poll())
        proc.kill()
        return
    print("server ready after", int(time.time() - start), "s")
    try:
        run_client(client_mode)
    finally:
        try:
            proc.stdin.write("stop\n")
            proc.stdin.flush()
            proc.wait(timeout=120)
        except Exception:
            proc.kill()
        print("server exit", proc.poll())
        log.close()


if MODE in ("singleplayer", "all"):
    run_client("singleplayer")
if MODE in ("server", "all"):
    run_server_and_client()
if MODE == "extra":
    run_client("extra")
if MODE == "clicks":
    run_client("clicks")
if MODE == "clicks-server":
    run_server_and_client("clicks-server")
