package com.ipmf.barc_demo.models;

public class SuppementaryRequestPojo {
    /*private String supplementary_id;
    private String supplementary_bark_town_code;
    private String town_village_name;
    private String priority_id;*/

    private String Census_Village_Town_Name;
    private String Census_Village_Town_Code;
    private String BARC_Town_Code;
    private String Original_Town_Village_Code;
    private String spl_priority;

    public String getCensus_Village_Town_Name() {
        return Census_Village_Town_Name;
    }

    public void setCensus_Village_Town_Name(String census_Village_Town_Name) {
        Census_Village_Town_Name = census_Village_Town_Name;
    }

    public String getCensus_Village_Town_Code() {
        return Census_Village_Town_Code;
    }

    public void setCensus_Village_Town_Code(String census_Village_Town_Code) {
        Census_Village_Town_Code = census_Village_Town_Code;
    }

    public String getBARC_Town_Code() {
        return BARC_Town_Code;
    }

    public void setBARC_Town_Code(String BARC_Town_Code) {
        this.BARC_Town_Code = BARC_Town_Code;
    }

    public String getOriginal_Town_Village_Code() {
        return Original_Town_Village_Code;
    }

    public void setOriginal_Town_Village_Code(String original_Town_Village_Code) {
        Original_Town_Village_Code = original_Town_Village_Code;
    }

    public String getSpl_priority() {
        return spl_priority;
    }

    public void setSpl_priority(String spl_priority) {
        this.spl_priority = spl_priority;
    }

    /*public String getSupplementary_id() {
        return supplementary_id;
    }

    public void setSupplementary_id(String supplementary_id) {
        this.supplementary_id = supplementary_id;
    }

    public String getSupplementary_bark_town_code() {
        return supplementary_bark_town_code;
    }

    public void setSupplementary_bark_town_code(String supplementary_bark_town_code) {
        this.supplementary_bark_town_code = supplementary_bark_town_code;
    }

    public String getTown_village_name() {
        return town_village_name;
    }

    public void setTown_village_name(String town_village_name) {
        this.town_village_name = town_village_name;
    }

    public String getPriority_id() {
        return priority_id;
    }

    public void setPriority_id(String priority_id) {
        this.priority_id = priority_id;
    }*/
}
