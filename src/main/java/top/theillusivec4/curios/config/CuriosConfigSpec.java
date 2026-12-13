/*
 * Copyright (c) 2026 uParis (Fabric port of Curios API)
 *
 * This file is part of Curios, a mod made for Minecraft.
 *
 * Curios is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published
 * by the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Curios is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with Curios.  If not, see <https://www.gnu.org/licenses/>.
 *
 */

package top.theillusivec4.curios.config;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.electronwill.nightconfig.core.io.WritingMode;
import com.electronwill.nightconfig.toml.TomlFormat;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import org.apache.commons.lang3.tuple.Pair;
import top.theillusivec4.curios.CuriosConstants;

/**
 * Fabric port: a small TOML configuration specification that replaces the NeoForge
 * {@code ModConfigSpec} of the original, backed by NightConfig (the library NeoForge configs are
 * built on). Same keys, sections, defaults, ranges and comments, so an existing NeoForge Curios
 * config file can be reused as is. Missing or invalid values are corrected and written back.
 */
public final class CuriosConfigSpec {

  private final List<ConfigValue<?>> values = new ArrayList<>();
  private final List<String> path = new ArrayList<>();
  private final List<String[]> sectionComments = new ArrayList<>();
  private String pendingComment;

  /**
   * Builds the values of a config holder, like {@code ModConfigSpec.Builder#configure}.
   *
   * @param consumer the config holder constructor
   * @param <T>      the config holder type
   * @return the holder and this specification
   */
  public <T> Pair<T, CuriosConfigSpec> configure(Function<CuriosConfigSpec, T> consumer) {
    return Pair.of(consumer.apply(this), this);
  }

  /**
   * Sets the comment of the next value or section.
   *
   * @param comment the comment
   * @return this builder
   */
  public CuriosConfigSpec comment(String comment) {
    this.pendingComment = comment.strip();
    return this;
  }

  /**
   * Opens a section.
   *
   * @param name the section name
   * @return this builder
   */
  public CuriosConfigSpec push(String name) {
    this.path.add(name);

    if (this.pendingComment != null) {
      this.sectionComments.add(new String[] {String.join(".", this.path), this.pendingComment});
      this.pendingComment = null;
    }
    return this;
  }

  /**
   * Closes the current section.
   *
   * @return this builder
   */
  public CuriosConfigSpec pop() {
    this.path.removeLast();
    return this;
  }

  /**
   * Kept for parity with the NeoForge builder: translation keys of a config screen, unused here.
   *
   * @param key the translation key
   * @return this builder
   */
  public CuriosConfigSpec translation(String key) {
    return this;
  }

  /**
   * Kept for parity with the NeoForge builder; the specification is usable right away.
   *
   * @return this builder
   */
  public CuriosConfigSpec build() {
    return this;
  }

  public BooleanValue define(String key, boolean defaultValue) {
    return this.add(new BooleanValue(this.key(key), this.takeComment(), defaultValue));
  }

  public IntValue defineInRange(String key, int defaultValue, int min, int max) {
    return this.add(new IntValue(this.key(key), this.takeComment(), defaultValue, min, max));
  }

  public <E extends Enum<E>> EnumValue<E> defineEnum(String key, E defaultValue) {
    return this.add(new EnumValue<>(this.key(key), this.takeComment(), defaultValue));
  }

  public ListValue defineList(String key, List<String> defaultValue,
                              Predicate<Object> elementValidator) {
    return this.add(
        new ListValue(this.key(key), this.takeComment(), defaultValue, elementValidator));
  }

  private <V extends ConfigValue<?>> V add(V value) {
    this.values.add(value);
    return value;
  }

  private String key(String key) {
    List<String> full = new ArrayList<>(this.path);
    full.add(key);
    return String.join(".", full);
  }

  private String takeComment() {
    String comment = this.pendingComment;
    this.pendingComment = null;
    return comment;
  }

  /**
   * Reads the file, corrects it and writes it back when it was missing or invalid. On error, every
   * value falls back to its default.
   *
   * @param file     the TOML file
   * @param template a file to copy when {@code file} does not exist yet, or null
   */
  public synchronized void load(Path file, Path template) {

    try {
      Files.createDirectories(file.getParent());

      if (!Files.exists(file) && template != null && Files.exists(template)) {
        Files.copy(template, file);
      }
      boolean existed = Files.exists(file);

      try (CommentedFileConfig config = CommentedFileConfig.builder(file, TomlFormat.instance())
          .sync().preserveInsertionOrder().writingMode(WritingMode.REPLACE).build()) {

        if (existed) {
          config.load();
        }
        boolean corrected = this.correct(config);

        if (!existed || corrected) {
          config.save();
        }
      }
    } catch (Exception e) {
      CuriosConstants.LOG.warn("Failed to load config {}, using defaults", file, e);
      this.values.forEach(ConfigValue::reset);
    }
  }

  private boolean correct(CommentedConfig config) {
    boolean corrected = false;

    for (String[] section : this.sectionComments) {

      if (!Objects.equals(config.getComment(section[0]), " " + section[1].replace("\n", "\n "))) {
        config.setComment(section[0], " " + section[1].replace("\n", "\n "));
      }
    }

    for (ConfigValue<?> value : this.values) {
      Object raw = config.get(value.key);

      if (!value.accept(raw)) {
        config.set(value.key, value.defaultRaw());
        value.reset();
        corrected = true;
      }

      if (value.comment != null) {
        config.setComment(value.key, " " + value.fullComment().replace("\n", "\n "));
      }
    }
    return corrected;
  }

  /**
   * A configuration value, read with {@link #get()} like the NeoForge config values.
   *
   * @param <T> the value type
   */
  public abstract static class ConfigValue<T> implements Supplier<T> {

    final String key;
    final String comment;
    final T defaultValue;
    private volatile T value;

    ConfigValue(String key, String comment, T defaultValue) {
      this.key = key;
      this.comment = comment;
      this.defaultValue = defaultValue;
      this.value = defaultValue;
    }

    @Override
    public T get() {
      return this.value;
    }

    /**
     * Overrides the current value, for values the server sends to the client.
     *
     * @param value the new value
     */
    public void set(T value) {
      this.value = value;
    }

    public T getDefault() {
      return this.defaultValue;
    }

    void reset() {
      this.value = this.defaultValue;
    }

    String fullComment() {
      return this.comment;
    }

    Object toRaw(T value) {
      return value;
    }

    Object defaultRaw() {
      return this.toRaw(this.defaultValue);
    }

    abstract boolean accept(Object raw);

    boolean store(T parsed) {
      this.value = parsed;
      return true;
    }
  }

  public static final class BooleanValue extends ConfigValue<Boolean> {

    BooleanValue(String key, String comment, Boolean defaultValue) {
      super(key, comment, defaultValue);
    }

    @Override
    boolean accept(Object raw) {
      return raw instanceof Boolean bool && this.store(bool);
    }
  }

  public static final class IntValue extends ConfigValue<Integer> {

    private final int min;
    private final int max;

    IntValue(String key, String comment, Integer defaultValue, int min, int max) {
      super(key, comment, defaultValue);
      this.min = min;
      this.max = max;
    }

    @Override
    String fullComment() {
      return this.comment + "\nRange: " + this.min + " ~ " + this.max;
    }

    @Override
    boolean accept(Object raw) {
      return raw instanceof Number number && number.longValue() == number.doubleValue()
          && number.longValue() >= this.min && number.longValue() <= this.max
          && this.store(number.intValue());
    }
  }

  public static final class EnumValue<E extends Enum<E>> extends ConfigValue<E> {

    EnumValue(String key, String comment, E defaultValue) {
      super(key, comment, defaultValue);
    }

    @Override
    String fullComment() {
      List<String> names = new ArrayList<>();

      for (E constant : this.defaultValue.getDeclaringClass().getEnumConstants()) {
        names.add(constant.name());
      }
      return this.comment + "\nAllowed Values: " + String.join(", ", names);
    }

    @Override
    Object toRaw(E value) {
      return value.name();
    }

    @Override
    boolean accept(Object raw) {

      if (raw instanceof String name) {

        for (E constant : this.defaultValue.getDeclaringClass().getEnumConstants()) {

          if (constant.name().equalsIgnoreCase(name.toUpperCase(Locale.ROOT))) {
            return this.store(constant);
          }
        }
      }
      return false;
    }
  }

  public static final class ListValue extends ConfigValue<List<? extends String>> {

    private final Predicate<Object> elementValidator;

    ListValue(String key, String comment, List<String> defaultValue,
              Predicate<Object> elementValidator) {
      super(key, comment, defaultValue);
      this.elementValidator = elementValidator;
    }

    @Override
    Object toRaw(List<? extends String> value) {
      return new ArrayList<>(value);
    }

    @Override
    boolean accept(Object raw) {

      if (raw instanceof List<?> list && list.stream().allMatch(this.elementValidator)) {
        List<String> result = new ArrayList<>();

        for (Object o : list) {
          result.add((String) o);
        }
        return this.store(List.copyOf(result));
      }
      return false;
    }
  }
}
