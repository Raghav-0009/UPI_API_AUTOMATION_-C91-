package api.requests;

import java.util.List;

public class ProgramWalletCreationRequest {
    private String splitTxn;
    private boolean allowWalletToLink;
    private String orgId;
    private boolean allowCustomerMoneyLoad;
    private String ledgerOrgId;
    private String name;
    private String description;
    private String balanceType;
    private Object startingBalance;
    private Object startingBalanceValidityPeriod;
    private boolean closedLoop;
    private String cardProgramId;
    private RulesJson rulesJson;

    public ProgramWalletCreationRequest(String splitTxn, boolean allowWalletToLink, String orgId,
                                        boolean allowCustomerMoneyLoad, String ledgerOrgId, String name,
                                        String description, String balanceType, Object startingBalance,
                                        Object startingBalanceValidityPeriod, boolean closedLoop,
                                        String cardProgramId, RulesJson rulesJson) {
        this.splitTxn = splitTxn;
        this.allowWalletToLink = allowWalletToLink;
        this.orgId = orgId;
        this.allowCustomerMoneyLoad = allowCustomerMoneyLoad;
        this.ledgerOrgId = ledgerOrgId;
        this.name = name;
        this.description = description;
        this.balanceType = balanceType;
        this.startingBalance = startingBalance;
        this.startingBalanceValidityPeriod = startingBalanceValidityPeriod;
        this.closedLoop = closedLoop;
        this.cardProgramId = cardProgramId;
        this.rulesJson = rulesJson;
    }

    // Getters
    public String getSplitTxn() { return splitTxn; }
    public boolean isAllowWalletToLink() { return allowWalletToLink; }
    public String getOrgId() { return orgId; }
    public boolean isAllowCustomerMoneyLoad() { return allowCustomerMoneyLoad; }
    public String getLedgerOrgId() { return ledgerOrgId; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getBalanceType() { return balanceType; }
    public Object getStartingBalance() { return startingBalance; }
    public Object getStartingBalanceValidityPeriod() { return startingBalanceValidityPeriod; }
    public boolean isClosedLoop() { return closedLoop; }
    public String getCardProgramId() { return cardProgramId; }
    public RulesJson getRulesJson() { return rulesJson; }

    public static class RulesJson {
        public String version, zeroFilterMatchBehaviour, balanceType;
        public List<Object> rules, cashbackRules;

        public RulesJson(String version, String zeroFilterMatchBehaviour, String balanceType,
                         List<Object> rules, List<Object> cashbackRules) {
            this.version = version;
            this.zeroFilterMatchBehaviour = zeroFilterMatchBehaviour;
            this.balanceType = balanceType;
            this.rules = rules;
            this.cashbackRules = cashbackRules;
        }
    }
}