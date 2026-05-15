package com.agriculture.enums;

public enum WeatherStatus {
    SUNNY("晴天"),
    CLOUDY("多云"),
    RAINY("雨天"),
    STORMY("暴雨");

    private String description;

    WeatherStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public boolean isSuitableForHarvest() {
        return this == SUNNY || this == CLOUDY;
    }
}
