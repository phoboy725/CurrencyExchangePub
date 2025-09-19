package com.exchange.dto;

public class ConversionResultDTO {
    private final Float rate;
    private final Float convertedAmount;
    private final String message;

    public ConversionResultDTO(Float rate, Float convertedAmount, String message) {
        this.rate = rate;
        this.convertedAmount = convertedAmount;
        this.message = message;
    }

    public Float getRate() {
        return rate;
    }

    public Float getConvertedAmount() {
        return convertedAmount;
    }

    public String getMessage() { return  message;}

}
