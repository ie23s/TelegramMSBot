package com.ie23s.telegram.botrunner.plugins.db.entities;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@SuppressWarnings({"WeakerAccess", "unused"})
@Table("chats_params")
public class ChatParam {

    @Id
    private Integer id;

    @Column("chat_id")
    private Long chatId;

    @Column("param")
    private String param;

    @Column("value")
    private String value;

    public ChatParam() {
    }

    public ChatParam(Integer id, Long chatId, String param, String value) {
        this.id = id;
        this.chatId = chatId;
        this.param = param;
        this.value = value;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Long getChatId() {
        return chatId;
    }

    public void setChatId(Long chatId) {
        this.chatId = chatId;
    }

    public String getParam() {
        return param;
    }

    public void setParam(String param) {
        this.param = param;
    }

    public String getValue() {
        return value;
    }

    public void setValue(Object value) {
        this.value = String.valueOf(value);
    }

    // --- getters with default -> update this.value ---

    public String getString() {
        return getString(null);
    }

    public String getString(String defaultValue) {
        if (value == null || value.isEmpty()) {
            this.value = defaultValue;
            return defaultValue;
        }
        return value;
    }

    public boolean getBoolean() {
        return getBoolean(false);
    }

    public boolean getBoolean(boolean defaultValue) {
        if (value == null) {
            this.value = Boolean.toString(defaultValue);
            return defaultValue;
        }
        try {
            return Boolean.parseBoolean(value);
        } catch (Exception ignore) {
            this.value = Boolean.toString(defaultValue);
            return defaultValue;
        }
    }

    public int getInt() {
        return getInt(0);
    }

    public int getInt(int defaultValue) {
        if (value == null) {
            this.value = Integer.toString(defaultValue);
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (Exception ignore) {
            this.value = Integer.toString(defaultValue);
            return defaultValue;
        }
    }

    public long getLong() {
        return getLong(0L);
    }

    public long getLong(long defaultValue) {
        if (value == null) {
            this.value = Long.toString(defaultValue);
            return defaultValue;
        }
        try {
            return Long.parseLong(value);
        } catch (Exception ignore) {
            this.value = Long.toString(defaultValue);
            return defaultValue;
        }
    }

    public double getDouble() {
        return getDouble(0d);
    }

    public double getDouble(double defaultValue) {
        if (value == null) {
            this.value = Double.toString(defaultValue);
            return defaultValue;
        }
        try {
            return Double.parseDouble(value);
        } catch (Exception ignore) {
            this.value = Double.toString(defaultValue);
            return defaultValue;
        }
    }

    public float getFloat() {
        return getFloat(0f);
    }

    public float getFloat(float defaultValue) {
        if (value == null) {
            this.value = Float.toString(defaultValue);
            return defaultValue;
        }
        try {
            return Float.parseFloat(value);
        } catch (Exception ignore) {
            this.value = Float.toString(defaultValue);
            return defaultValue;
        }
    }

    public short getShort() {
        return getShort((short) 0);
    }

    public short getShort(short defaultValue) {
        if (value == null) {
            this.value = Short.toString(defaultValue);
            return defaultValue;
        }
        try {
            return Short.parseShort(value);
        } catch (Exception ignore) {
            this.value = Short.toString(defaultValue);
            return defaultValue;
        }
    }

    public byte getByte() {
        return getByte((byte) 0);
    }

    public byte getByte(byte defaultValue) {
        if (value == null) {
            this.value = Byte.toString(defaultValue);
            return defaultValue;
        }
        try {
            return Byte.parseByte(value);
        } catch (Exception ignore) {
            this.value = Byte.toString(defaultValue);
            return defaultValue;
        }
    }

    public char getChar() {
        return getChar('\0');
    }

    public char getChar(char defaultValue) {
        if (value == null || value.isEmpty()) {
            this.value = String.valueOf(defaultValue);
            return defaultValue;
        }
        try {
            return value.charAt(0);
        } catch (Exception ignore) {
            this.value = String.valueOf(defaultValue);
            return defaultValue;
        }
    }
}
