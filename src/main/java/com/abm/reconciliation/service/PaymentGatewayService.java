package com.abm.reconciliation.service;

import com.abm.reconciliation.masterdata.GatewayCode;
import com.abm.reconciliation.masterdata.GatewayFileType;
import com.abm.reconciliation.masterdata.PaymentGateway;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PaymentGatewayService {

    public List<PaymentGateway> getActiveGateways() {

        List<PaymentGateway> gateways = new ArrayList<>();

        gateways.add(new PaymentGateway(
                GatewayCode.IDBI_GETEPAY.name(),
                "IDBI Getepay",
                true));

        gateways.add(new PaymentGateway(
                GatewayCode.ICICI_TPSL.name(),
                "ICICI TechProcess",
                true));

        gateways.add(new PaymentGateway(
                GatewayCode.QR_COLLECTION.name(),
                "QR Collection",
                true));

        return gateways;
    }
}