package com.abm.reconciliation.masterdata;

public class PaymentGateway {

    private String gatewayCode;
    private String gatewayName;
    private boolean active;

    public PaymentGateway() {
    }

    public PaymentGateway(String gatewayCode,
                          String gatewayName,
                          boolean active) {

        this.gatewayCode = gatewayCode;
        this.gatewayName = gatewayName;
        this.active = active;
    }

    public String getGatewayCode() {
        return gatewayCode;
    }

    public void setGatewayCode(String gatewayCode) {
        this.gatewayCode = gatewayCode;
    }

    public String getGatewayName() {
        return gatewayName;
    }

    public void setGatewayName(String gatewayName) {
        this.gatewayName = gatewayName;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}