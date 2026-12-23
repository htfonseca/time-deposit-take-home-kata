package org.ikigaidigital.timedeposit.controller;

import org.ikigaidigital.timedeposit.controller.resource.TimeDepositResponse;
import org.ikigaidigital.timedeposit.controller.resource.WithdrawalResponse;
import org.junit.jupiter.api.Test;
import org.yaml.snakeyaml.Yaml;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.RecordComponent;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The response classes are written by hand, so this checks that their fields match openapi.yaml.
 */
class OpenApiContractTest {
    @Test
    void responsesHaveTheFieldsOfTheContract() throws IOException {
        assertThat(fieldsOf(TimeDepositResponse.class)).isEqualTo(contractFieldsOf("TimeDepositResponse"));
        assertThat(fieldsOf(WithdrawalResponse.class)).isEqualTo(contractFieldsOf("WithdrawalResponse"));
    }

    private static List<String> fieldsOf(Class<? extends Record> response) {
        return Arrays.stream(response.getRecordComponents()).map(RecordComponent::getName).toList();
    }

    private static List<String> contractFieldsOf(String schema) throws IOException {
        try (InputStream contract = OpenApiContractTest.class.getResourceAsStream("/static/openapi.yaml")) {
            Object node = new Yaml().load(contract);
            for (String key : List.of("components", "schemas", schema, "properties")) {
                node = ((Map<?, ?>) node).get(key);
            }
            return ((Map<?, ?>) node).keySet().stream().map(String::valueOf).toList();
        }
    }
}
