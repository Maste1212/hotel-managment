package com.hotel.model;

import javafx.beans.property.*;

public class Inventory {
    private final IntegerProperty id;
    private final StringProperty itemName;
    private final IntegerProperty quantity;
    private final IntegerProperty threshold;
    private final StringProperty category;
    private final StringProperty type;
    private final StringProperty usage;
    private final StringProperty lifespan;
    private final BooleanProperty repairable;
    private final BooleanProperty rebuildable;
    private final StringProperty unit;
    private final DoubleProperty price;

    // International Standard Attributes
    private final StringProperty sku;            // Barcode/SKU
    private final StringProperty supplier;       // Vendor Info
    private final StringProperty expiryDate;     // For perishables/chemicals
    private final StringProperty location;       // Aisle/Shelf/Bin
    private final IntegerProperty minOrderQty;   // MOQ
    private final IntegerProperty leadTime;      // Days to restock
    private final BooleanProperty hazardous;    // Safety indicator

    public Inventory(int id, String itemName, int quantity, int threshold, 
                     String category, String type, String usage, String lifespan, 
                     boolean repairable, boolean rebuildable, String unit, double price,
                     String sku, String supplier, String expiryDate, String location,
                     int minOrderQty, int leadTime, boolean hazardous) {
        this.id = new SimpleIntegerProperty(id);
        this.itemName = new SimpleStringProperty(itemName);
        this.quantity = new SimpleIntegerProperty(quantity);
        this.threshold = new SimpleIntegerProperty(threshold);
        this.category = new SimpleStringProperty(category);
        this.type = new SimpleStringProperty(type);
        this.usage = new SimpleStringProperty(usage);
        this.lifespan = new SimpleStringProperty(lifespan);
        this.repairable = new SimpleBooleanProperty(repairable);
        this.rebuildable = new SimpleBooleanProperty(rebuildable);
        this.unit = new SimpleStringProperty(unit);
        this.price = new SimpleDoubleProperty(price);

        this.sku = new SimpleStringProperty(sku);
        this.supplier = new SimpleStringProperty(supplier);
        this.expiryDate = new SimpleStringProperty(expiryDate);
        this.location = new SimpleStringProperty(location);
        this.minOrderQty = new SimpleIntegerProperty(minOrderQty);
        this.leadTime = new SimpleIntegerProperty(leadTime);
        this.hazardous = new SimpleBooleanProperty(hazardous);
    }

    /**
     * Legacy constructor for backward compatibility.
     */
    public Inventory(int id, String itemName, int quantity, int threshold, 
                     String category, String type, String usage, String lifespan, 
                     boolean repairable, boolean rebuildable, String unit, double price) {
        this(id, itemName, quantity, threshold, category, type, usage, lifespan, 
             repairable, rebuildable, unit, price, "SKU-" + id, "General Supplier", "N/A", "Main Store", 1, 3, false);
    }

    public int getId() { return id.get(); }
    public IntegerProperty idProperty() { return id; }
    public void setId(int id) { this.id.set(id); }

    public String getItemName() { return itemName.get(); }
    public StringProperty itemNameProperty() { return itemName; }
    public void setItemName(String name) { this.itemName.set(name); }

    public int getQuantity() { return quantity.get(); }
    public IntegerProperty quantityProperty() { return quantity; }
    public void setQuantity(int qty) { this.quantity.set(qty); }

    public int getThreshold() { return threshold.get(); }
    public IntegerProperty thresholdProperty() { return threshold; }
    public void setThreshold(int threshold) { this.threshold.set(threshold); }

    public String getCategory() { return category.get(); }
    public StringProperty categoryProperty() { return category; }
    public void setCategory(String category) { this.category.set(category); }

    public String getType() { return type.get(); }
    public StringProperty typeProperty() { return type; }
    public void setType(String type) { this.type.set(type); }

    public String getUsage() { return usage.get(); }
    public StringProperty usageProperty() { return usage; }
    public void setUsage(String usage) { this.usage.set(usage); }

    public String getLifespan() { return lifespan.get(); }
    public StringProperty lifespanProperty() { return lifespan; }
    public void setLifespan(String lifespan) { this.lifespan.set(lifespan); }

    public boolean isRepairable() { return repairable.get(); }
    public BooleanProperty repairableProperty() { return repairable; }
    public void setRepairable(boolean repairable) { this.repairable.set(repairable); }

    public boolean isRebuildable() { return rebuildable.get(); }
    public BooleanProperty rebuildableProperty() { return rebuildable; }
    public void setRebuildable(boolean rebuildable) { this.rebuildable.set(rebuildable); }

    public String getUnit() { return unit.get(); }
    public StringProperty unitProperty() { return unit; }
    public void setUnit(String unit) { this.unit.set(unit); }

    public double getPrice() { return price.get(); }
    public DoubleProperty priceProperty() { return price; }
    public void setPrice(double price) { this.price.set(price); }

    // International Standard Getters/Setters
    public String getSku() { return sku.get(); }
    public StringProperty skuProperty() { return sku; }
    public void setSku(String sku) { this.sku.set(sku); }

    public String getSupplier() { return supplier.get(); }
    public StringProperty supplierProperty() { return supplier; }
    public void setSupplier(String supplier) { this.supplier.set(supplier); }

    public String getExpiryDate() { return expiryDate.get(); }
    public StringProperty expiryDateProperty() { return expiryDate; }
    public void setExpiryDate(String expiryDate) { this.expiryDate.set(expiryDate); }

    public String getLocation() { return location.get(); }
    public StringProperty locationProperty() { return location; }
    public void setLocation(String location) { this.location.set(location); }

    public int getMinOrderQty() { return minOrderQty.get(); }
    public IntegerProperty minOrderQtyProperty() { return minOrderQty; }
    public void setMinOrderQty(int qty) { this.minOrderQty.set(qty); }

    public int getLeadTime() { return leadTime.get(); }
    public IntegerProperty leadTimeProperty() { return leadTime; }
    public void setLeadTime(int days) { this.leadTime.set(days); }

    public boolean isHazardous() { return hazardous.get(); }
    public BooleanProperty hazardousProperty() { return hazardous; }
    public void setHazardous(boolean hazardous) { this.hazardous.set(hazardous); }
}
