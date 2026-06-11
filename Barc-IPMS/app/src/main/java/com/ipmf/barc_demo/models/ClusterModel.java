/*
 * Copyright (c)  2020. Indev Consultancy Private Limited,
 * Auther : Vimal Kumar
 * Date : 2020/12/15
 * Modified Date :
 * Modified By :
 */

package com.ipmf.barc_demo.models;

public class ClusterModel {
    private static final String TABLE_NAME="cluster" ;

    public static final String COLUMN_LOCAL_ID="local_id";
    public static final String COLUMN_ID="id";
    public static final String COLUMN_CLUSTER_NO="cluster_no";
    public static final String COLUMN_CENSUS_STATE_CODE="Census_State_Code";
    public static final String COLUMN_STATE_NAME="State_Name";
    public static final String COLUMN_TOWN_VILLAGE_CLASS="Town_Village_Class";
    public static final String COLUMN_CENSUS_DISTRICT_CODE="Census_District_Code";
    public static final String COLUMN_CENSUS_DISTRICT_NAME="Census_District_Name";
    public static final String COLUMN_CENSUS_VILLAGE_TOWN_CODE="Census_Village_Town_Code";
    public static final String COLUMN_CENSUS_VILLAGE_TOWN_NAME="Census_Village_Town_Name";
    public static final String COLUMN_UA_COMPONENT="UA_Component";
    public static final String COLUMN_UA_COMPONENT_CODE="UA_Component_code";
    public static final String COLUMN_BARC_TOWN_CODE="BARC_Town_Code";
    public static final String COLUMN_ORIGINAL_TOWN_VILLAGE="Original_Town_Village";
    public static final String COLUMN_ORIGINAL_TOWN_VILLAGE_CODE="Original_Town_Village_Code";
    public static final String COLUMN_SAMPLING_TOWN_CLASS="Sampling_town_class";
    public static final String COLUMN_SP_NO="SP_No";
    public static final String COLUMN_ORIGINAL_ADDRESS="Original_address";
    public static final String COLUMN_AFTER_VOTER_ADDRESS="After_10_Voter_Address";
    public static final String COLUMN_PREVIOUS_VOTER_ADDRESS="Previous_10_Voter_Address";
    public static final String COLUMN_PINCODE="Pincode";
    public static final String COLUMN_OPERATOR_AGENCY="Operator_Agency";
    public static final String COLUMN_LOCK_STATUS="lock_status";
    public static final String COLUMN_BI_WEIGHTING_TOWN_CLASS="BI_Weighting_town_class";
    public static final String COLUMN_USER_ID="user_id";
    public static final String COLUMN_NCCC_CATAGORY="NCC_catagory";
    public static final String COLUMN_FLAG="flag";
    public static final String COLUMN_STATUS="status";
    public static final String COLUMN_SAMPLE_SIZE="sample_size";
    public static final String COLUMN_NCCS_CATAGORY="nccs_category";
    public static final String COLUMN_completed_record="completed_record";
    public static final String COLUMN_SELECTED_VOTER_NO="Selected_Voter_No";
    public static final String COLUMN_EP_ADDRESS="EP_address";
    public static final String COLUMN_REJECTED="tot_rejected";
    public static final String COLUMN_TERMINATED="tot_terminated";
    public static final String COLUMN_supplementary_status="supplementary_status";
    public static final String COLUMN_spl_reason="spl_reason";
    public static final String COLUMN_rejected_list="rejected_list";
    public static final String COLUMN_State_Group="State_Group";
    public static final String COLUMN_Status_Type="Status_Type";
    public static final String COLUMN_SKIP_COUNT="last_survey_skip";
    public static final String COLUMN_last_survey_id="last_survey_id";
    public static final String COLUMN_skipped_reason="skipped_reason";
    public static final String COLUMN_phase_name="phase_name";
    public static final String COLUMN_latest_address="latest_address";
    public static final String COLUMN_State_Group_id="State_Group_id";
    public static final String COLUMN_detailed_tc="detailed_tc";
    public static final String COLUMN_tot_submitted="tot_submitted";
    public static final String COLUMN_tot_halted="tot_halted";
    public static final String COLUMN_tot_accepted="tot_accepted";
    public static final String COLUMN_city_master_id="city_master_id";
    public static final String COLUMN_area="area";
    public static final String COLUMN_city_pincode="city_pincode";
    public static final String COLUMN_subarea="subarea";
    public static final String COLUMN_landmark="landmark";
    public static final String COLUMN_sample_size_per_landmark="sample_size_per_landmark";
    public static final String COLUMN_city_name="city_name";
    public static final String COLUMN_name="name";
    public static final String COLUMN_email="email";
    public static final String COLUMN_age="age";
    public static final String COLUMN_gender="gender";
    public static final String COLUMN_phone_number="phone_number";
    public static final String COLUMN_how_many_bedroom_h="how_many_bedroom_h";
    public static final String COLUMN_purchase_price_car="purchase_price_car";
    public static final String COLUMN_television_tv="television_tv";
    public static final String COLUMN_refrigerator="refrigerator";
    public static final String COLUMN_washing_machine="washing_machine";
    public static final String COLUMN_air_conditioner="air_conditioner";
    public static final String COLUMN_microwave_oven="microwave_oven";
    public static final String COLUMN_laptop_desktop_t="laptop_desktop_t";
    public static final String COLUMN_mobile_phone="mobile_phone";
    public static final String COLUMN_electric_fan="electric_fan";
    public static final String COLUMN_how_many_tv_set="how_many_tv_set";
    public static final String COLUMN_msor="msor";
    public static final String COLUMN_household_is_located="household_is_located";
    public static final String COLUMN_current_city_name="current_city_name";
    public static final String COLUMN_nccs_classification="nccs_classification";
    public static final String COLUMN_state_id="state_id";

    public static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE_NAME + "("
                    + COLUMN_LOCAL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + COLUMN_ID + " INTEGER ,"
                    + COLUMN_CLUSTER_NO + " TEXT ,"
                    + COLUMN_CENSUS_STATE_CODE + " TEXT ,"
                    + COLUMN_STATE_NAME + " TEXT ,"
                    + COLUMN_TOWN_VILLAGE_CLASS + " TEXT ,"
                    + COLUMN_CENSUS_DISTRICT_CODE + " TEXT ,"
                    + COLUMN_CENSUS_DISTRICT_NAME + " TEXT ,"
                    + COLUMN_CENSUS_VILLAGE_TOWN_CODE + " TEXT ,"
                    + COLUMN_CENSUS_VILLAGE_TOWN_NAME + " TEXT ,"
                    + COLUMN_UA_COMPONENT + " TEXT ,"
                    + COLUMN_UA_COMPONENT_CODE + " TEXT ,"
                    + COLUMN_BARC_TOWN_CODE + " TEXT ,"
                    + COLUMN_ORIGINAL_TOWN_VILLAGE + " TEXT ,"
                    + COLUMN_ORIGINAL_TOWN_VILLAGE_CODE + " TEXT ,"
                    + COLUMN_SAMPLING_TOWN_CLASS + " TEXT ,"
                    + COLUMN_SP_NO + " TEXT ,"
                    + COLUMN_AFTER_VOTER_ADDRESS + " TEXT ,"
                    + COLUMN_ORIGINAL_ADDRESS + " TEXT ,"
                    + COLUMN_PREVIOUS_VOTER_ADDRESS + " TEXT ,"
                    + COLUMN_PINCODE + " TEXT ,"
                    + COLUMN_OPERATOR_AGENCY + " TEXT ,"
                    + COLUMN_LOCK_STATUS + " TEXT ,"
                    + COLUMN_BI_WEIGHTING_TOWN_CLASS+ " TEXT ,"
                    + COLUMN_USER_ID+ " TEXT ,"
                    + COLUMN_NCCC_CATAGORY+ " TEXT ,"
                    + COLUMN_FLAG + " INTEGER DEFAULT 0 ,"
                    + COLUMN_NCCS_CATAGORY + " TEXT ,"
                    + COLUMN_completed_record + " INTEGER DEFAULT 0 ,"
                    + COLUMN_REJECTED + " INTEGER DEFAULT 0 ,"
                    + COLUMN_TERMINATED + " INTEGER DEFAULT 0 ,"
                    + COLUMN_supplementary_status + " TEXT ,"
                    + COLUMN_spl_reason + " TEXT ,"
                    + COLUMN_rejected_list + " TEXT ,"
                    + COLUMN_State_Group + " TEXT ,"
                    + COLUMN_Status_Type + " TEXT ,"
                    + COLUMN_last_survey_id + " TEXT ,"
                    + COLUMN_skipped_reason + " TEXT ,"
                    + COLUMN_phase_name + " TEXT ,"
                    + COLUMN_latest_address + " TEXT ,"
                    + COLUMN_State_Group_id + " TEXT ,"
                    + COLUMN_detailed_tc + " TEXT ,"
                    + COLUMN_tot_submitted + " TEXT ,"
                    + COLUMN_tot_halted + " TEXT ,"
                    + COLUMN_tot_accepted + " TEXT ,"
                    + COLUMN_SKIP_COUNT + " INTEGER DEFAULT 0 ,"
                    + COLUMN_SELECTED_VOTER_NO + " TEXT ,"
                    + COLUMN_EP_ADDRESS + " TEXT ,"
                    + COLUMN_city_master_id + " TEXT ,"
                    + COLUMN_area + " TEXT ,"
                    + COLUMN_city_pincode + " TEXT ,"
                    + COLUMN_subarea + " TEXT ,"
                    + COLUMN_landmark + " TEXT ,"
                    + COLUMN_sample_size_per_landmark + " TEXT ,"
                    + COLUMN_city_name + " TEXT ,"
                    + COLUMN_name + " TEXT ,"
                    + COLUMN_email + " TEXT ,"
                    + COLUMN_age + " TEXT ,"
                    + COLUMN_gender + " TEXT ,"
                    + COLUMN_phone_number + " TEXT ,"
                    + COLUMN_how_many_bedroom_h + " TEXT ,"
                    + COLUMN_purchase_price_car + " TEXT ,"
                    + COLUMN_television_tv + " TEXT ,"
                    + COLUMN_refrigerator + " TEXT ,"
                    + COLUMN_washing_machine + " TEXT ,"
                    + COLUMN_air_conditioner + " TEXT ,"
                    + COLUMN_microwave_oven + " TEXT ,"
                    + COLUMN_laptop_desktop_t + " TEXT ,"
                    + COLUMN_mobile_phone + " TEXT ,"
                    + COLUMN_electric_fan + " TEXT ,"
                    + COLUMN_how_many_tv_set + " TEXT ,"
                    + COLUMN_msor + " TEXT ,"
                    + COLUMN_household_is_located + " TEXT ,"
                    + COLUMN_current_city_name + " TEXT ,"
                    + COLUMN_nccs_classification + " TEXT ,"
                    + COLUMN_state_id + " TEXT ,"
                    + COLUMN_SAMPLE_SIZE + " INTEGER DEFAULT 0 ,"
                    + COLUMN_STATUS + " INTEGER DEFAULT 0 "
                    + ")";

    private String local_id;
    private String user_id;
    private String cluster_no;
    private String Census_State_Code;
    private String State_Name;
    private String Town_Village_Class;
    private String Census_District_Code;
    private String Census_District_Name;
    private String Census_Village_Town_Code;
    private String Census_Village_Town_Name;
    private String UA_Component;
    private String UA_Component_code;
    private String BARC_Town_Code;
    private String Original_Town_Village;
    private String Original_Town_Village_Code;
    private String Sampling_town_class;
    private String SP_No;
    private String original_address;
    private String After_10_Voter_Address;
    private String Previous_10_Voter_Address;
    private String Operator_Agency;
    private String lock_status;
    //    private int city_id;
//    private int city_code;
    private String clu_code;
    private String pincode;
    private String BI_Weighting_town_class;
    private String EP_address;
    private String supplementary_status;
    private String SPL_census_code;
    private String SPL_priority;
    private String SPL_bark_town_code;
    private String SPL_reason;
    private String SPL_requester;
    private String SPL_request_id;
    private String rejected_reason;
    private String Status_Type;
    private String skip_count;
    private String last_survey_id;
    private String skipped_reason;
    private String phase_name;
    private String city_master_id;
    private String area;
    private String city_pincode;
    private String subarea;
    private String landmark;
    private String sample_size_per_landmark;
    private String city_name;

    private String name;
    private String email;
    private String age;
    private String gender;
    private String pincode2;
    private String phone_number;
    private String how_many_bedroom_h;
    private String purchase_price_car;
    private String television_tv;
    private String refrigerator;
    private String washing_machine;
    private String air_conditioner;
    private String microwave_oven;
    private String laptop_desktop_t;
    private String mobile_phone;
    private String electric_fan;
    private String how_many_tv_set;
    private String msor;
    private String household_is_located;
    private String appliction_type;
    private String lastAddress;
    private String State_Group_id;
    private String detailed_tc;
    private String state_id;

    public String getState_id() {
        return state_id;
    }

    public void setState_id(String state_id) {
        this.state_id = state_id;
    }

    public String getLastAddress() {
        return lastAddress;
    }

    public void setLastAddress(String lastAddress) {
        this.lastAddress = lastAddress;
    }

    public String getState_Group_id() {
        return State_Group_id;
    }

    public void setState_Group_id(String state_Group_id) {
        State_Group_id = state_Group_id;
    }

    public String getDetailed_tc() {
        return detailed_tc;
    }

    public void setDetailed_tc(String detailed_tc) {
        this.detailed_tc = detailed_tc;
    }

    public String getAppliction_type() {
        return appliction_type;
    }

    public void setAppliction_type(String appliction_type) {
        this.appliction_type = appliction_type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAge() {
        return age;
    }

    public void setAge(String age) {
        this.age = age;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getPincode2() {
        return pincode2;
    }

    public void setPincode2(String pincode2) {
        this.pincode2 = pincode2;
    }

    public String getPhone_number() {
        return phone_number;
    }

    public void setPhone_number(String phone_number) {
        this.phone_number = phone_number;
    }

    public String getHow_many_bedroom_h() {
        return how_many_bedroom_h;
    }

    public void setHow_many_bedroom_h(String how_many_bedroom_h) {
        this.how_many_bedroom_h = how_many_bedroom_h;
    }

    public String getPurchase_price_car() {
        return purchase_price_car;
    }

    public void setPurchase_price_car(String purchase_price_car) {
        this.purchase_price_car = purchase_price_car;
    }

    public String getTelevision_tv() {
        return television_tv;
    }

    public void setTelevision_tv(String television_tv) {
        this.television_tv = television_tv;
    }

    public String getRefrigerator() {
        return refrigerator;
    }

    public void setRefrigerator(String refrigerator) {
        this.refrigerator = refrigerator;
    }

    public String getWashing_machine() {
        return washing_machine;
    }

    public void setWashing_machine(String washing_machine) {
        this.washing_machine = washing_machine;
    }

    public String getAir_conditioner() {
        return air_conditioner;
    }

    public void setAir_conditioner(String air_conditioner) {
        this.air_conditioner = air_conditioner;
    }

    public String getMicrowave_oven() {
        return microwave_oven;
    }

    public void setMicrowave_oven(String microwave_oven) {
        this.microwave_oven = microwave_oven;
    }

    public String getLaptop_desktop_t() {
        return laptop_desktop_t;
    }

    public void setLaptop_desktop_t(String laptop_desktop_t) {
        this.laptop_desktop_t = laptop_desktop_t;
    }

    public String getMobile_phone() {
        return mobile_phone;
    }

    public void setMobile_phone(String mobile_phone) {
        this.mobile_phone = mobile_phone;
    }

    public String getElectric_fan() {
        return electric_fan;
    }

    public void setElectric_fan(String electric_fan) {
        this.electric_fan = electric_fan;
    }

    public String getHow_many_tv_set() {
        return how_many_tv_set;
    }

    public void setHow_many_tv_set(String how_many_tv_set) {
        this.how_many_tv_set = how_many_tv_set;
    }

    public String getMsor() {
        return msor;
    }

    public void setMsor(String msor) {
        this.msor = msor;
    }

    public String getHousehold_is_located() {
        return household_is_located;
    }

    public void setHousehold_is_located(String household_is_located) {
        this.household_is_located = household_is_located;
    }

    public String getCity_name() {
        return city_name;
    }

    public void setCity_name(String city_name) {
        this.city_name = city_name;
    }

    public String getCity_master_id() {
        return city_master_id;
    }

    public void setCity_master_id(String city_master_id) {
        this.city_master_id = city_master_id;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public String getCity_pincode() {
        return city_pincode;
    }

    public void setCity_pincode(String city_pincode) {
        this.city_pincode = city_pincode;
    }

    public String getSubarea() {
        return subarea;
    }

    public void setSubarea(String subarea) {
        this.subarea = subarea;
    }

    public String getLandmark() {
        return landmark;
    }

    public void setLandmark(String landmark) {
        this.landmark = landmark;
    }

    public String getSample_size_per_landmark() {
        return sample_size_per_landmark;
    }

    public void setSample_size_per_landmark(String sample_size_per_landmark) {
        this.sample_size_per_landmark = sample_size_per_landmark;
    }

    public String getPhase_name() {
        return phase_name;
    }

    public void setPhase_name(String phase_name) {
        this.phase_name = phase_name;
    }

    public String getLast_survey_id() {
        return last_survey_id;
    }

    public void setLast_survey_id(String last_survey_id) {
        this.last_survey_id = last_survey_id;
    }

    public String getSkipped_reason() {
        return skipped_reason;
    }

    public void setSkipped_reason(String skipped_reason) {
        this.skipped_reason = skipped_reason;
    }

    public String getSkip_count() {
        return skip_count;
    }

    public void setSkip_count(String skip_count) {
        this.skip_count = skip_count;
    }

    public String getStatus_Type() {
        return Status_Type;
    }

    public void setStatus_Type(String status_Type) {
        Status_Type = status_Type;
    }

    public String getRejected_reason() {
        return rejected_reason;
    }

    public void setRejected_reason(String rejected_reason) {
        this.rejected_reason = rejected_reason;
    }

    public String getSPL_census_code() {
        return SPL_census_code;
    }

    public void setSPL_census_code(String SPL_census_code) {
        this.SPL_census_code = SPL_census_code;
    }

    public String getSPL_priority() {
        return SPL_priority;
    }

    public void setSPL_priority(String SPL_priority) {
        this.SPL_priority = SPL_priority;
    }

    public String getSPL_bark_town_code() {
        return SPL_bark_town_code;
    }

    public void setSPL_bark_town_code(String SPL_bark_town_code) {
        this.SPL_bark_town_code = SPL_bark_town_code;
    }

    public String getSPL_requester() {
        return SPL_requester;
    }

    public void setSPL_requester(String SPL_requester) {
        this.SPL_requester = SPL_requester;
    }

    public String getSPL_request_id() {
        return SPL_request_id;
    }

    public void setSPL_request_id(String SPL_request_id) {
        this.SPL_request_id = SPL_request_id;
    }

    public String getSPL_reason() {
        return SPL_reason;
    }

    public void setSPL_reason(String SPL_reason) {
        this.SPL_reason = SPL_reason;
    }

    public String getSupplementary_status() {
        return supplementary_status;
    }

    public void setSupplementary_status(String supplementary_status) {
        this.supplementary_status = supplementary_status;
    }

    public String getEP_address() {
        return EP_address;
    }

    public void setEP_address(String EP_address) {
        this.EP_address = EP_address;
    }

    public String getBI_Weighting_town_class() {
        return BI_Weighting_town_class;
    }

    public void setBI_Weighting_town_class(String BI_Weighting_town_class) {
        this.BI_Weighting_town_class = BI_Weighting_town_class;
    }

//    public int getCity_code() {
//        return city_code;
//    }
//
//    public void setCity_code(int city_code) {
//        this.city_code = city_code;
//    }
//
//    public int getCity_id() {
//        return city_id;
//    }
//
//    public void setCity_id(int city_id) {
//        this.city_id = city_id;
//    }

    public String getClu_code() {
        return clu_code;
    }

    public void setClu_code(String clu_code) {
        this.clu_code = clu_code;
    }

    public String getPincode() {
        return pincode;
    }

    public void setPincode(String pincode) {
        this.pincode = pincode;
    }

    public String getCensus_State_Code() {
        return Census_State_Code;
    }

    public void setCensus_State_Code(String census_State_Code) {
        Census_State_Code = census_State_Code;
    }

    public String getCensus_District_Code() {
        return Census_District_Code;
    }

    public void setCensus_District_Code(String census_District_Code) {
        Census_District_Code = census_District_Code;
    }

    public String getOriginal_Town_Village() {
        return Original_Town_Village;
    }

    public void setOriginal_Town_Village(String original_Town_Village) {
        Original_Town_Village = original_Town_Village;
    }

    public String getOriginal_Town_Village_Code() {
        return Original_Town_Village_Code;
    }

    public void setOriginal_Town_Village_Code(String original_Town_Village_Code) {
        Original_Town_Village_Code = original_Town_Village_Code;
    }

    public String getSampling_town_class() {
        return Sampling_town_class;
    }

    public void setSampling_town_class(String sampling_town_class) {
        Sampling_town_class = sampling_town_class;
    }

    public String getSP_No() {
        return SP_No;
    }

    public void setSP_No(String SP_No) {
        this.SP_No = SP_No;
    }

    public String getAfter_10_Voter_Address() {
        return After_10_Voter_Address;
    }

    public void setAfter_10_Voter_Address(String after_10_Voter_Address) {
        After_10_Voter_Address = after_10_Voter_Address;
    }

    public String getPrevious_10_Voter_Address() {
        return Previous_10_Voter_Address;
    }

    public void setPrevious_10_Voter_Address(String previous_10_Voter_Address) {
        Previous_10_Voter_Address = previous_10_Voter_Address;
    }

    public String getOperator_Agency() {
        return Operator_Agency;
    }

    public void setOperator_Agency(String operator_Agency) {
        Operator_Agency = operator_Agency;
    }

    public String getLock_status() {
        return lock_status;
    }

    public void setLock_status(String lock_status) {
        this.lock_status = lock_status;
    }

    public String getCluster_no() {
        return cluster_no;
    }

    public void setCluster_no(String cluster_no) {
        this.cluster_no = cluster_no;
    }

    public String getState_Name() {
        return State_Name;
    }

    public void setState_Name(String state_Name) {
        State_Name = state_Name;
    }

    public String getTown_Village_Class() {
        return Town_Village_Class;
    }

    public void setTown_Village_Class(String town_Village_Class) {
        Town_Village_Class = town_Village_Class;
    }

    public String getCensus_District_Name() {
        return Census_District_Name;
    }

    public void setCensus_District_Name(String census_District_Name) {
        Census_District_Name = census_District_Name;
    }

    public String getCensus_Village_Town_Code() {
        return Census_Village_Town_Code;
    }

    public void setCensus_Village_Town_Code(String census_Village_Town_Code) {
        Census_Village_Town_Code = census_Village_Town_Code;
    }

    public String getCensus_Village_Town_Name() {
        return Census_Village_Town_Name;
    }

    public void setCensus_Village_Town_Name(String census_Village_Town_Name) {
        Census_Village_Town_Name = census_Village_Town_Name;
    }

    public String getUA_Component() {
        return UA_Component;
    }

    public void setUA_Component(String UA_Component) {
        this.UA_Component = UA_Component;
    }

    public String getUA_Component_code() {
        return UA_Component_code;
    }

    public void setUA_Component_code(String UA_Component_code) {
        this.UA_Component_code = UA_Component_code;
    }

    public String getBARC_Town_Code() {
        return BARC_Town_Code;
    }

    public void setBARC_Town_Code(String BARC_Town_Code) {
        this.BARC_Town_Code = BARC_Town_Code;
    }

    public String getUser_id() {
        return user_id;
    }

    public void setUser_id(String user_id) {
        this.user_id = user_id;
    }

    public String getOriginal_address() {
        return original_address;
    }

    public void setOriginal_address(String original_address) {
        this.original_address = original_address;
    }

    private String NCC_catagory,sample_size;
    public String getNCCCatagory() { return NCC_catagory; }
    public void setNCCCatagory(String NCC_catagory) {
        this.NCC_catagory = NCC_catagory;
    }
    public String getsample_size() { return sample_size; }
    public void setsample_size(String sample_size) {
        this.sample_size = sample_size;
    }


}
