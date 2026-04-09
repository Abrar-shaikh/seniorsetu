package com.example.seniorsetu;
import com.google.firebase.firestore.Exclude;

// Scheme.java
public class Scheme {
    private String id;
    private String schemeName;
    private String shortDescription;
    private String longDescription;
    private String eligibility;
    private int ageFrom;
    private int ageTo;
    private String schemeCategory;
    private String benefits;
    private String state;
    private String governmentLevel;
    private String community;
    private String feesRequired;
    private String contactInfo;
    private String portalLink;
    private long timestamp;

    // Empty constructor required for Firestore
    public Scheme() {}

    public Scheme(String schemeName, String shortDescription, String longDescription,
                  String eligibility, int ageFrom, int ageTo, String schemeCategory,
                  String benefits, String state, String governmentLevel, String community,
                  String feesRequired, String contactInfo, String portalLink) {
        this.schemeName = schemeName;
        this.shortDescription = shortDescription;
        this.longDescription = longDescription;
        this.eligibility = eligibility;
        this.ageFrom = ageFrom;
        this.ageTo = ageTo;
        this.schemeCategory = schemeCategory;
        this.benefits = benefits;
        this.state = state;
        this.governmentLevel = governmentLevel;
        this.community = community;
        this.feesRequired = feesRequired;
        this.contactInfo = contactInfo;
        this.portalLink = portalLink;
        this.timestamp = System.currentTimeMillis();
    }

    // Getters and Setters
    @Exclude
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getSchemeName() { return schemeName; }
    public void setSchemeName(String schemeName) { this.schemeName = schemeName; }

    public String getShortDescription() { return shortDescription; }
    public void setShortDescription(String shortDescription) { this.shortDescription = shortDescription; }

    public String getLongDescription() { return longDescription; }
    public void setLongDescription(String longDescription) { this.longDescription = longDescription; }

    public String getEligibility() { return eligibility; }
    public void setEligibility(String eligibility) { this.eligibility = eligibility; }

    public int getAgeFrom() { return ageFrom; }
    public void setAgeFrom(int ageFrom) { this.ageFrom = ageFrom; }

    public int getAgeTo() { return ageTo; }
    public void setAgeTo(int ageTo) { this.ageTo = ageTo; }

    public String getSchemeCategory() { return schemeCategory; }
    public void setSchemeCategory(String schemeCategory) { this.schemeCategory = schemeCategory; }

    public String getBenefits() { return benefits; }
    public void setBenefits(String benefits) { this.benefits = benefits; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getGovernmentLevel() { return governmentLevel; }
    public void setGovernmentLevel(String governmentLevel) { this.governmentLevel = governmentLevel; }

    public String getCommunity() { return community; }
    public void setCommunity(String community) { this.community = community; }

    public String getFeesRequired() { return feesRequired; }
    public void setFeesRequired(String feesRequired) { this.feesRequired = feesRequired; }

    public String getContactInfo() { return contactInfo; }
    public void setContactInfo(String contactInfo) { this.contactInfo = contactInfo; }

    public String getPortalLink() { return portalLink; }
    public void setPortalLink(String portalLink) { this.portalLink = portalLink; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}