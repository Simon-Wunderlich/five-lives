package com.horse.Models;

import com.opencsv.bean.CsvBindByName;

public class Item {
    @CsvBindByName(column = "Item_ID", required = true)
    public String id;
    @CsvBindByName(column = "True_Weight", required = true)
    public double weight;
    @CsvBindByName(column = "Mean", required = true)
    public int mean;
    @CsvBindByName(column = "StDev", required = true)
    public double stDev;
    @CsvBindByName(column = "Min", required = true)
    public int min;
    @CsvBindByName(column = "Max", required = true)
    public int max;
}
