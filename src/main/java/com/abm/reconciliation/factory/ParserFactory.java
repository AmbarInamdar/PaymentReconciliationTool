package com.abm.reconciliation.factory;

import com.abm.reconciliation.common.Reconcilable;
import com.abm.reconciliation.masterdata.GatewayCode;
import com.abm.reconciliation.parser.gateway.GatewayParser;
import com.abm.reconciliation.parser.gateway.IdbiGatewayParser;
import com.abm.reconciliation.parser.gateway.TpslGatewayParser;
import com.abm.reconciliation.parser.gateway.QrGatewayParser;
import com.abm.reconciliation.parser.gateway.VizpayGatewayParser;
import org.springframework.stereotype.Component;

@Component
public class ParserFactory {

    private final IdbiGatewayParser idbiGatewayParser;
    private final TpslGatewayParser tpslGatewayParser;
    private final QrGatewayParser qrGatewayParser;
    private final VizpayGatewayParser vizpayGatewayParser;

    public ParserFactory(
            IdbiGatewayParser idbiGatewayParser,
            TpslGatewayParser tpslGatewayParser,
            QrGatewayParser qrGatewayParser,
            VizpayGatewayParser vizpayGatewayParser) {

        this.idbiGatewayParser = idbiGatewayParser;
        this.tpslGatewayParser = tpslGatewayParser;
        this.qrGatewayParser = qrGatewayParser;
        this.vizpayGatewayParser = vizpayGatewayParser;
    }

    public GatewayParser<? extends Reconcilable> getParser(
            String gatewayCode) {

        if (GatewayCode.IDBI_GETEPAY.name()
                .equals(gatewayCode)) {

            return idbiGatewayParser;
        }

        if (GatewayCode.ICICI_TPSL.name()
                .equals(gatewayCode)) {

            return tpslGatewayParser;
        }

        if (GatewayCode.QR_COLLECTION.name()
                .equals(gatewayCode)) {

            return qrGatewayParser;
        }

        if (GatewayCode.ICICI_VIZPAY.name()
                .equals(gatewayCode)) {

            return vizpayGatewayParser;
        }

        throw new IllegalArgumentException(
                "Unsupported Gateway : " + gatewayCode);
    }
}