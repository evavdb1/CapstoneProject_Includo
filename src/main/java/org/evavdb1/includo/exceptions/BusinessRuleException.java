package org.evavdb1.includo.exceptions;

public class BusinessRuleException extends RuntimeException {

    private String rule;
    private String context;

    public BusinessRuleException(String message) {
        super(message);
    }

    public BusinessRuleException(String rule, String context) {
        super(String.format("Business rule violated: %s (%s)", rule, context));
        this.rule = rule;
        this.context = context;
    }

    public String getRule() {        return rule;    }
    public String getContext() {        return context;    }
}