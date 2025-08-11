package com.example.petrolpump;

public class SurveyModel {
    private int id;
    private String name;
    private String brand;
    private int noOfMachines;
    private String companyName;
    private String machineModel;
    private String noc;
    private String kForm;
    private String ownerName;
    private String cnic;
    private String phone;
    private double latitude;
    private double longitude;
    private String imagePath;

    public SurveyModel(int id, String name, String imagePath, String brand, int noOfMachines, String companyName, String machineModel, String noc, String kForm, String ownerName, String cnic, String phone, double latitude, double longitude) {
        this.id = id;
        this.name = name;
        this.imagePath = imagePath;
        this.brand = brand;
        this.noOfMachines = noOfMachines;
        this.companyName = companyName;
        this.machineModel = machineModel;
        this.noc = noc;
        this.kForm = kForm;
        this.ownerName = ownerName;
        this.cnic = cnic;
        this.phone = phone;
        this.latitude = latitude;
        this.longitude = longitude;
    }
    public SurveyModel(String name, String imagePath, String ownerName) {
        this.name = name;
        this.imagePath = imagePath;
        this.ownerName = ownerName;
    }
    public int getId() {
        return id;
    }
    public String getName() {
        return name;
    }
    public String getBrand() {
        return brand;
    }
    public int getNoOfMachines() {
        return noOfMachines;
    }
    public String getCompanyName() {
        return companyName;
    }
    public String getMachineModel() {
        return machineModel;
    }
    public String getNoc() {
        return noc;
    }
    public String getkForm() {
        return kForm;
    }
    public String getOwnerName() {
        return ownerName;
    }
    public String getCnic() {
        return cnic;
    }
    public String getPhone() {
        return phone;
    }
    public double getLatitude() {
        return latitude;
    }
    public double getLongitude() {
        return longitude;
    }
    public String getImagePath() {
        return imagePath;
    }
}
