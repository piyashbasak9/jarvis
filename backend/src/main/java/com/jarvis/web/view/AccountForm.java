package com.jarvis.web.view;

import com.jarvis.account.AccountDtos;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;

public class AccountForm {
    @NotBlank
    private String name;

    @NotBlank
    private String type = "BANK";

    private String institution;

    @Pattern(regexp = "[A-Za-z]{3}", message = "Use a 3-letter currency code")
    private String currency = "BDT";

    @DecimalMin(value = "0.00")
    private BigDecimal openingBalance = BigDecimal.ZERO;

    public AccountDtos.CreateRequest toRequest() {
        return new AccountDtos.CreateRequest(name, type, institution, currency, openingBalance);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getInstitution() {
        return institution;
    }

    public void setInstitution(String institution) {
        this.institution = institution;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public BigDecimal getOpeningBalance() {
        return openingBalance;
    }

    public void setOpeningBalance(BigDecimal openingBalance) {
        this.openingBalance = openingBalance;
    }
}
