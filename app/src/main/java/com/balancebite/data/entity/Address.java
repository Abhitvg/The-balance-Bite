package com.balancebite.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "addresses")
public class Address {
    @PrimaryKey
    @NonNull
    public String id = "";

    public String userId;
    public String street;
    public String city;
    public String state;
    public String zip;
    public double lat;
    public double lng;
    public boolean isDefault;

    public Address() {}
}
