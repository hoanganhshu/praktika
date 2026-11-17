package com.nanova.language.meliya.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "dictionary_words")
public class DictionaryWordEntity {
    @Id
    private Long id;

    @Column(nullable = false)
    private String word;
    private String pinyin;
    @Column(name = "meaning_text")
    private String meaningText;

    protected DictionaryWordEntity() {}

    public Long getId() { return id; }
    public String getWord() { return word; }
    public String getPinyin() { return pinyin; }
    public String getMeaningText() { return meaningText; }
}
