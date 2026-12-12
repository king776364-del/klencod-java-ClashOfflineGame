package com.example.clashofflinegame;

public class Player {
    private String id;
    private int gold;
    private int elixir;
    private int gems;
    private int shards;

    public Player() {
        // توليد ID عشوائي من 7 أرقام
        this.id = String.valueOf((int) ((Math.random() * (9999999 - 1000000)) + 1000000));
        this.gold = 5000;
        this.elixir = 5000;
        this.gems = 5000;
        this.shards = 5000;
    }

    public String getId() { return id; }
    public int getGold() { return gold; }
    public int getElixir() { return elixir; }
    public int getGems() { return gems; }
    public int getShards() { return shards; }

    public void addGold(int amount) { this.gold += amount; }
    public void addElixir(int amount) { this.elixir += amount; }
    public void addGems(int amount) { this.gems += amount; }
    public void addShards(int amount) { this.shards += amount; }

    public boolean removeElixir(int amount) {
        if (this.elixir >= amount) {
            this.elixir -= amount;
            return true;
        }
        return false;
    }
}
