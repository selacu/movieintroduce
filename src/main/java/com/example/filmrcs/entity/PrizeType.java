package com.example.filmrcs.entity;

public enum PrizeType {
    FREE_TICKET("免费电影票", 0.0, 1),
    FIVE_YUAN("5元优惠券", 5.0, 2),
    ONE_YUAN("1元优惠券", 1.0, 5);

    private final String description;
    private final Double value;
    private final int count;

    PrizeType(String description, Double value, int count) {
        this.description = description;
        this.value = value;
        this.count = count;
    }

    public String getDescription() {
        return description;
    }

    public Double getValue() {
        return value;
    }

    public int getCount() {
        return count;
    }
}
