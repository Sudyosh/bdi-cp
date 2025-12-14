package th.or.bdi.fund.domain.valueobject;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import th.or.bdi.fund.exception.base.BaseBadRequestException;

public class FieldOptions {
    private final String jsonValue;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private FieldOptions(String jsonValue) {
        this.jsonValue = jsonValue;
    }

    public static FieldOptions of(String jsonValue) {
        if (jsonValue == null || jsonValue.trim().isEmpty()) {
            return new FieldOptions("{}");
        }
        return new FieldOptions(jsonValue);
    }

    public static FieldOptions createOptions(List<Option> options) {
        if (options == null || options.isEmpty()) {
            return new FieldOptions("[]");
        }
        try {
            return new FieldOptions(new ObjectMapper().writeValueAsString(options));
        } catch (JsonProcessingException e) {
            throw new BaseBadRequestException("Failed to serialize options: " + e.getMessage());
        }
    }

    public static FieldOptions fromOptions(List<Option> options) {
        return createOptions(options);
    }

    public String getValue() {
        return jsonValue;
    }

    public List<Option> getOptions() {
        try {
            if (jsonValue == null || jsonValue.trim().isEmpty()) {
                return List.of();
            }
            return objectMapper.readValue(jsonValue, new TypeReference<List<Option>>() {
            });
        } catch (JsonProcessingException e) {
            throw new BaseBadRequestException("Invalid field options JSON: " + e.getMessage());
        }
    }

    public boolean hasOptions() {
        List<Option> options = getOptions();
        return options != null && !options.isEmpty();
    }

    public boolean isValidValue(String value) {
        List<Option> options = getOptions();
        return options.stream().anyMatch(option -> option.getValue().equals(value));
    }

    public boolean isValidValues(List<String> values) {
        if (values == null || values.isEmpty()) {
            return true;
        }
        return values.stream().allMatch(this::isValidValue);
    }

    public String getOptionLabel(String value) {
        List<Option> options = getOptions();
        return options.stream()
                .filter(option -> option.getValue().equals(value))
                .findFirst()
                .map(Option::getLabel)
                .orElse(value);
    }

    public List<String> getOptionLabels(List<String> values) {
        if (values == null || values.isEmpty()) {
            return List.of();
        }
        return values.stream()
                .map(this::getOptionLabel)
                .collect(Collectors.toList());
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null || getClass() != obj.getClass())
            return false;
        FieldOptions that = (FieldOptions) obj;
        return Objects.equals(jsonValue, that.jsonValue);
    }

    @Override
    public int hashCode() {
        return Objects.hash(jsonValue);
    }

    @Override
    public String toString() {
        return jsonValue;
    }

    // Inner class for option
    public static class Option {
        private String value;
        private String label;

        @JsonCreator
        public Option(@JsonProperty("value") String value, @JsonProperty("label") String label) {
            this.value = value;
            this.label = label;
        }

        // Default constructor for Jackson
        public Option() {
        }

        public String getValue() {
            return value;
        }

        public String getLabel() {
            return label;
        }

        // Setters for Jackson deserialization
        public void setValue(String value) {
            this.value = value;
        }

        public void setLabel(String label) {
            this.label = label;
        }

        // Custom deserializer for List<Option>
        public static class ListDeserializer extends com.fasterxml.jackson.databind.JsonDeserializer<List<Option>> {
            @Override
            public List<Option> deserialize(com.fasterxml.jackson.core.JsonParser p,
                    com.fasterxml.jackson.databind.DeserializationContext ctxt)
                    throws java.io.IOException {
                com.fasterxml.jackson.core.JsonToken token = p.getCurrentToken();

                if (token == com.fasterxml.jackson.core.JsonToken.VALUE_STRING) {
                    // If it's a string, try to parse it as JSON
                    String strValue = p.getValueAsString();
                    if (strValue == null || strValue.trim().isEmpty()) {
                        return List.of();
                    }
                    try {
                        ObjectMapper mapper = new ObjectMapper();
                        return mapper.readValue(strValue, new TypeReference<List<Option>>() {
                        });
                    } catch (Exception e) {
                        return List.of();
                    }
                } else if (token == com.fasterxml.jackson.core.JsonToken.START_ARRAY) {
                    // If it's an array, deserialize normally
                    ObjectMapper mapper = new ObjectMapper();
                    return mapper.readValue(p, new TypeReference<List<Option>>() {
                    });
                }

                return List.of();
            }
        }
    }
}
