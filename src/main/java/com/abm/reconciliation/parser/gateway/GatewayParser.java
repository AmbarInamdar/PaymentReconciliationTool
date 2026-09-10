package com.abm.reconciliation.parser.gateway;

import com.abm.reconciliation.common.Reconcilable;

import java.nio.file.Path;
import java.util.List;

public interface GatewayParser<T extends Reconcilable> {

    List<T> parse(Path filePath) throws Exception;

}