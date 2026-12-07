package com.example.tickets;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum Category {
    @JsonProperty("bug") BUG,
    @JsonProperty("feature") FEATURE,
    @JsonProperty("billing") BILLING,
    @JsonProperty("account") ACCOUNT,
    @JsonProperty("other") OTHER,
}
