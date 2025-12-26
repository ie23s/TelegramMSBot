// File: entities/CallbackEntity.java
package com.ie23s.telegram.botrunner.db.entities;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Table("callbacks")
public class Callback {

    @Id
    private Integer id;

    @Column("chat_id")
    private Long chatId;

    @Column("user_id")
    private Long userId;

    @Column("data")
    private String dataJson;

    @Column("created")
    private LocalDateTime created;

    @Column("active")
    private Boolean active;

    public Callback() {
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

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getDataJson() {
        return dataJson;
    }

    public void setDataJson(String dataJson) {
        this.dataJson = dataJson;
    }

    public LocalDateTime getCreated() {
        return created;
    }

    public void setCreated(LocalDateTime created) {
        this.created = created;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    /**
     * Converts JSON stored in dataJson to an object.
     */
    public <T> T dataAs(ObjectMapper mapper, Class<T> clazz) {
        if (mapper == null) throw new IllegalArgumentException("mapper is null");
        if (clazz == null) throw new IllegalArgumentException("clazz is null");
        if (dataJson == null) return null;

        try {
            return mapper.readValue(dataJson, clazz);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid JSON in dataJson", e);
        }
    }

    /**
     * Converts JSON stored in dataJson to an object with a generic type.
     */
    public <T> T dataAs(ObjectMapper mapper, TypeReference<T> type) {
        if (mapper == null) throw new IllegalArgumentException("mapper is null");
        if (type == null) throw new IllegalArgumentException("type is null");
        if (dataJson == null) return null;

        try {
            return mapper.readValue(dataJson, type);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid JSON in dataJson", e);
        }
    }

    /**
     * Serializes an object into JSON and stores it in dataJson.
     */
    public void setData(ObjectMapper mapper, Object value) {
        if (mapper == null) throw new IllegalArgumentException("mapper is null");
        if (value == null) throw new IllegalArgumentException("value is null");

        try {
            this.dataJson = mapper.writeValueAsString(value);
        } catch (Exception e) {
            throw new IllegalArgumentException("Cannot serialize value to JSON", e);
        }
    }
}
