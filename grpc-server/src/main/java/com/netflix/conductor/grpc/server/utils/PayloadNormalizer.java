/*
 * Copyright 2025 Conductor Authors.
 * <p>
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except in compliance with
 * the License. You may obtain a copy of the License at
 * <p>
 * http://www.apache.org/licenses/LICENSE-2.0
 * <p>
 * Unless required by applicable law or agreed to in writing, software distributed under the License is distributed on
 * an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the License for the
 * specific language governing permissions and limitations under the License.
 */
package com.netflix.conductor.grpc.server.utils;

import java.util.*;

import org.springframework.stereotype.Component;

import com.netflix.conductor.grpc.ProtoMapper;

import com.google.protobuf.Struct;
import com.google.protobuf.Value;

@Component
public class PayloadNormalizer {
    private final ProtoMapper protoMapper = ProtoMapper.INSTANCE;

    public Map<String, Object> cleanNulls(Map<String, Object> input) {
        Map<String, Object> cleaned = new HashMap<>();
        for (Map.Entry<String, Object> entry : input.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();

            if (value == null) {
                if (isNumericKey(key)) {
                    cleaned.put(key, 0); // default angka
                } else if (isBooleanKey(key)) {
                    cleaned.put(key, false); // default boolean
                } else {
                    cleaned.put(key, ""); // default string
                }
            } else if (value instanceof Map) {
                cleaned.put(key, cleanNulls((Map<String, Object>) value));
            } else if (value instanceof List) {
                cleaned.put(key, cleanNullList((List<Object>) value));
            } else {
                cleaned.put(key, value);
            }
        }
        return cleaned;
    }

    @SuppressWarnings("unchecked")
    private List<Object> cleanNullList(List<Object> list) {
        List<Object> cleaned = new ArrayList<>();
        for (Object item : list) {
            if (item == null) {
                cleaned.add(0); // default angka kalau ketahuan null
            } else if (item instanceof Map) {
                cleaned.add(cleanNulls((Map<String, Object>) item));
            } else if (item instanceof List) {
                cleaned.add(cleanNullList((List<Object>) item));
            } else {
                cleaned.add(item);
            }
        }
        return cleaned;
    }

    /**
     * Convert Map<String, Value> from gRPC request into Map<String, Object> (primitive, Map, List).
     */
    //    public Map<String, Object> normalizeInput(Map<String, Value> input) {
    //        Map<String, Object> result = new LinkedHashMap<>();
    //        input.forEach((k, v) -> result.put(k, protoMapper.fromProto(v)));
    //        return result;
    //    }
    public Map<String, Object> normalizeInput(Map<?, Value> input) {
        Map<String, Object> result = new LinkedHashMap<>();
        input.forEach((k, v) -> result.put(String.valueOf(k), protoMapper.fromProto(v)));
        return result;
    }

    private Map<String, Object> normalizeStruct(Struct struct) {
        Map<String, Object> normalized = new HashMap<>();
        for (Map.Entry<String, Value> entry : struct.getFieldsMap().entrySet()) {
            normalized.put(entry.getKey(), fromValue(entry.getValue()));
        }
        return normalized;
    }

    private Object fromValue(Value value) {
        if (value.hasStringValue()) return value.getStringValue();
        if (value.hasNumberValue()) return value.getNumberValue();
        if (value.hasBoolValue()) return value.getBoolValue();
        if (value.hasStructValue()) return normalizeStruct(value.getStructValue());
        if (value.hasListValue())
            return value.getListValue().getValuesList(); // bisa expand lebih lanjut
        return null;
    }

    private boolean isNumericKey(String key) {
        return key.toLowerCase().matches(".*(id|daya|biaya|jumlah|nilai|total).*");
    }

    private boolean isBooleanKey(String key) {
        return key.toLowerCase().matches(".*(is_|has_|flag).*");
    }
}
