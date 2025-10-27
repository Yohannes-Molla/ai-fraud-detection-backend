package com.example.Fraud.Detection.Demo.dto;

public enum Rule {
    HAS_ACTIVE_LOAN,
    FUZZY_SIMILARITY,
    MULTIPLE_APPLICATION,// multiple application with in 24 hours
    BLACKLISTED,
    DATA_ALTERING, //
    REGISTERED_TIN,
    REGISTERED_NID,
    ALL_GOOD
}
