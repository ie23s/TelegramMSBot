package com.ie23s.telegram.botrunner.plugins.db.entities;

public interface IUserParam {

    String getParam();

    void setParam(String param);

    String getValue();

    void setValue(Object value);

    // --- getters with default -> update this.value ---

    String getString();

    String getString(String defaultValue);

    boolean getBoolean();

    boolean getBoolean(boolean defaultValue);

    int getInt();

    int getInt(int defaultValue);

    long getLong();

    long getLong(long defaultValue);

    double getDouble();

    double getDouble(double defaultValue);

    float getFloat();

    float getFloat(float defaultValue);

    short getShort();

    short getShort(short defaultValue);

    byte getByte();

    byte getByte(byte defaultValue);

    char getChar();

    char getChar(char defaultValue);
}
