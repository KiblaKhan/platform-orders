package com.tgcs.ecp.orders.domain.valueobjects;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class CatalogItem
{
  private String catalogId;
  private String itemId;
  private List<NLSText> description;
  private List<String> aliases;
  private boolean quantityRequired;
  private boolean quantityAllowed;
  private BigDecimal minimumQuantity;
  private BigDecimal maximumQuantity;
  private boolean quantityChangeAllowed;
  private UnitOfMeasure salesUnitOfMeasure;
  private boolean priceEntryRequired;
  private boolean priceChangeAllowed;
  private CurrencyAmount priceChangeMinimumAmount;
  private CurrencyAmount priceChangeMaximumAmount;
  private boolean blockedForSale;
  private BigDecimal customerMinimumAge;
  private BigDecimal operatorMinimumAge;
  private List<String> linkedItems;
  private boolean depositItem;
  private HashMap<String, Object> attributes;

  public CatalogItem()
  {
    this.catalogId = "";
    this.itemId = "";
    this.description = new ArrayList<>();
    this.aliases = new ArrayList<>();
    this.quantityRequired = false;
    this.quantityAllowed = false;
    this.minimumQuantity = BigDecimal.ZERO;
    this.maximumQuantity = BigDecimal.TEN;
    this.quantityChangeAllowed = false;
    this.salesUnitOfMeasure = new UnitOfMeasure().setUom("");
    this.priceEntryRequired = false;
    this.priceChangeAllowed = false;
    this.priceChangeMinimumAmount = new CurrencyAmount();
    this.priceChangeMaximumAmount = new CurrencyAmount();
    this.blockedForSale = false;
    this.customerMinimumAge = BigDecimal.ZERO;
    this.operatorMinimumAge = BigDecimal.ZERO;
    this.linkedItems = new ArrayList<>();
    this.depositItem = false;
    this.attributes = new HashMap<>();
  }

  public String getCatalogId()
  {
    return catalogId;
  }

  public CatalogItem setCatalogId(String catalogId)
  {
    this.catalogId = catalogId;
    return this;
  }

  public String getItemId()
  {
    return itemId;
  }

  public CatalogItem setItemId(String itemId)
  {
    this.itemId = itemId;
    return this;
  }

  public List<NLSText> getDescription()
  {
    return description;
  }

  public CatalogItem setDescription(List<NLSText> description)
  {
    this.description = description;
    return this;
  }

  public List<String> getAliases()
  {
    return aliases;
  }

  public CatalogItem setAliases(List<String> aliases)
  {
    this.aliases = aliases;
    return this;
  }

  public boolean isQuantityRequired()
  {
    return quantityRequired;
  }

  public CatalogItem setQuantityRequired(boolean quantityRequired)
  {
    this.quantityRequired = quantityRequired;
    return this;
  }

  public boolean isQuantityAllowed()
  {
    return quantityAllowed;
  }

  public CatalogItem setQuantityAllowed(boolean quantityAllowed)
  {
    this.quantityAllowed = quantityAllowed;
    return this;
  }

  public BigDecimal getMinimumQuantity()
  {
    return minimumQuantity;
  }

  public CatalogItem setMinimumQuantity(BigDecimal minimumQuantity)
  {
    this.minimumQuantity = minimumQuantity;
    return this;
  }

  public BigDecimal getMaximumQuantity()
  {
    return maximumQuantity;
  }

  public CatalogItem setMaximumQuantity(BigDecimal maximumQuantity)
  {
    this.maximumQuantity = maximumQuantity;
    return this;
  }

  public boolean isQuantityChangeAllowed()
  {
    return quantityChangeAllowed;
  }

  public CatalogItem setQuantityChangeAllowed(boolean quantityChangeAllowed)
  {
    this.quantityChangeAllowed = quantityChangeAllowed;
    return this;
  }

  public UnitOfMeasure getSalesUnitOfMeasure()
  {
    return salesUnitOfMeasure;
  }

  public CatalogItem setSalesUnitOfMeasure(UnitOfMeasure salesUnitOfMeasure)
  {
    this.salesUnitOfMeasure = salesUnitOfMeasure;
    return this;
  }

  public boolean isPriceEntryRequired()
  {
    return priceEntryRequired;
  }

  public CatalogItem setPriceEntryRequired(boolean priceEntryRequired)
  {
    this.priceEntryRequired = priceEntryRequired;
    return this;
  }

  public boolean isPriceChangeAllowed()
  {
    return priceChangeAllowed;
  }

  public CatalogItem setPriceChangeAllowed(boolean priceChangeAllowed)
  {
    this.priceChangeAllowed = priceChangeAllowed;
    return this;
  }

  public CurrencyAmount getPriceChangeMinimumAmount()
  {
    return priceChangeMinimumAmount;
  }

  public CatalogItem setPriceChangeMinimumAmount(CurrencyAmount priceChangeMinimumAmount)
  {
    this.priceChangeMinimumAmount = priceChangeMinimumAmount;
    return this;
  }

  public CurrencyAmount getPriceChangeMaximumAmount()
  {
    return priceChangeMaximumAmount;
  }

  public CatalogItem setPriceChangeMaximumAmount(CurrencyAmount priceChangeMaximumAmount)
  {
    this.priceChangeMaximumAmount = priceChangeMaximumAmount;
    return this;
  }

  public boolean isBlockedForSale()
  {
    return blockedForSale;
  }

  public CatalogItem setBlockedForSale(boolean blockedForSale)
  {
    this.blockedForSale = blockedForSale;
    return this;
  }

  public BigDecimal getCustomerMinimumAge()
  {
    return customerMinimumAge;
  }

  public CatalogItem setCustomerMinimumAge(BigDecimal customerMinimumAge)
  {
    this.customerMinimumAge = customerMinimumAge;
    return this;
  }

  public BigDecimal getOperatorMinimumAge()
  {
    return operatorMinimumAge;
  }

  public CatalogItem setOperatorMinimumAge(BigDecimal operatorMinimumAge)
  {
    this.operatorMinimumAge = operatorMinimumAge;
    return this;
  }

  public List<String> getLinkedItems()
  {
    return linkedItems;
  }

  public CatalogItem setLinkedItems(List<String> linkedItems)
  {
    this.linkedItems = linkedItems;
    return this;
  }

  public boolean isDepositItem()
  {
    return depositItem;
  }

  public CatalogItem setDepositItem(boolean depositItem)
  {
    this.depositItem = depositItem;
    return this;
  }

  public HashMap<String, Object> getAttributes()
  {
    return attributes;
  }

  public CatalogItem setAttributes(HashMap<String, Object> attributes)
  {
    this.attributes = attributes;
    return this;
  }
}
