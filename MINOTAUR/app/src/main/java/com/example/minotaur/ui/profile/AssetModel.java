package com.example.minotaur.ui.profile;

public class AssetModel {
    private String name;
    private String symbol;
    private String price;
    private int icon;

    public AssetModel(String name, String symbol, String price, int icon) {
        this.name = name;
        this.symbol = symbol;
        this.price = price;
        this.icon = icon;
    }

    public String getName() { return name; }
    public String getSymbol() { return symbol; }
    public String getPrice() { return price; }
    public int getIcon() { return icon; }
}
