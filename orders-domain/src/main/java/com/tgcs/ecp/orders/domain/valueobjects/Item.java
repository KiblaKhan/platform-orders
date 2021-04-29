package com.tgcs.ecp.orders.domain.valueobjects;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;

public class Item
{
  private String catalogId;
  private String itemId;
  private List<NLSText> description;
  private List<String> aliases;
  private boolean isQuantityRequired;
  private boolean isQuantityAllowed;
  private BigDecimal minimumQuantity;
  private BigDecimal maximumQuantity;
  private boolean isQuantityChangeAllowed;
  private UnitOfMeasure salesUnitOfMeasure;
  private boolean isPriceEntryRequired;
  private boolean isPriceChangeAllowed;
  private CurrencyAmount priceChangeMinimumAmount;
  private CurrencyAmount priceChangeMaximumAmount;
  private boolean isBlockedForSale;
  private int customerMinimumAge;
  private int operatorMinimumAge;
  private List<String> linkedItems;
  private boolean isDepositItem;
  private HashMap<String, Object> attributes;

  public String getCatalogId()
  {
    return catalogId;
  }

  public Item setCatalogId(String catalogId)
  {
    this.catalogId = catalogId;
    return this;
  }

  public String getItemId()
  {
    return itemId;
  }

  public Item setItemId(String itemId)
  {
    this.itemId = itemId;
    return this;
  }

  public List<NLSText> getDescription()
  {
    return description;
  }

  public Item setDescription(List<NLSText> description)
  {
    this.description = description;
    return this;
  }

  public List<String> getAliases()
  {
    return aliases;
  }

  public Item setAliases(List<String> aliases)
  {
    this.aliases = aliases;
    return this;
  }

  public boolean isQuantityRequired()
  {
    return isQuantityRequired;
  }

  public Item setQuantityRequired(boolean quantityRequired)
  {
    isQuantityRequired = quantityRequired;
    return this;
  }

  public boolean isQuantityAllowed()
  {
    return isQuantityAllowed;
  }

  public Item setQuantityAllowed(boolean quantityAllowed)
  {
    isQuantityAllowed = quantityAllowed;
    return this;
  }

  public BigDecimal getMinimumQuantity()
  {
    return minimumQuantity;
  }

  public Item setMinimumQuantity(BigDecimal minimumQuantity)
  {
    this.minimumQuantity = minimumQuantity;
    return this;
  }

  public BigDecimal getMaximumQuantity()
  {
    return maximumQuantity;
  }

  public Item setMaximumQuantity(BigDecimal maximumQuantity)
  {
    this.maximumQuantity = maximumQuantity;
    return this;
  }

  public boolean isQuantityChangeAllowed()
  {
    return isQuantityChangeAllowed;
  }

  public Item setQuantityChangeAllowed(boolean quantityChangeAllowed)
  {
    isQuantityChangeAllowed = quantityChangeAllowed;
    return this;
  }

  public UnitOfMeasure getSalesUnitOfMeasure()
  {
    return salesUnitOfMeasure;
  }

  public Item setSalesUnitOfMeasure(UnitOfMeasure salesUnitOfMeasure)
  {
    this.salesUnitOfMeasure = salesUnitOfMeasure;
    return this;
  }

  public boolean isPriceEntryRequired()
  {
    return isPriceEntryRequired;
  }

  public Item setPriceEntryRequired(boolean priceEntryRequired)
  {
    isPriceEntryRequired = priceEntryRequired;
    return this;
  }

  public boolean isPriceChangeAllowed()
  {
    return isPriceChangeAllowed;
  }

  public Item setPriceChangeAllowed(boolean priceChangeAllowed)
  {
    isPriceChangeAllowed = priceChangeAllowed;
    return this;
  }

  public CurrencyAmount getPriceChangeMinimumAmount()
  {
    return priceChangeMinimumAmount;
  }

  public Item setPriceChangeMinimumAmount(CurrencyAmount priceChangeMinimumAmount)
  {
    this.priceChangeMinimumAmount = priceChangeMinimumAmount;
    return this;
  }

  public CurrencyAmount getPriceChangeMaximumAmount()
  {
    return priceChangeMaximumAmount;
  }

  public Item setPriceChangeMaximumAmount(CurrencyAmount priceChangeMaximumAmount)
  {
    this.priceChangeMaximumAmount = priceChangeMaximumAmount;
    return this;
  }

  public boolean isBlockedForSale()
  {
    return isBlockedForSale;
  }

  public Item setBlockedForSale(boolean blockedForSale)
  {
    isBlockedForSale = blockedForSale;
    return this;
  }

  public int getCustomerMinimumAge()
  {
    return customerMinimumAge;
  }

  public Item setCustomerMinimumAge(int customerMinimumAge)
  {
    this.customerMinimumAge = customerMinimumAge;
    return this;
  }

  public int getOperatorMinimumAge()
  {
    return operatorMinimumAge;
  }

  public Item setOperatorMinimumAge(int operatorMinimumAge)
  {
    this.operatorMinimumAge = operatorMinimumAge;
    return this;
  }

  public List<String> getLinkedItems()
  {
    return linkedItems;
  }

  public Item setLinkedItems(List<String> linkedItems)
  {
    this.linkedItems = linkedItems;
    return this;
  }

  public boolean isDepositItem()
  {
    return isDepositItem;
  }

  public Item setDepositItem(boolean depositItem)
  {
    isDepositItem = depositItem;
    return this;
  }

  public HashMap<String, Object> getAttributes()
  {
    return attributes;
  }

  public Item setAttributes(HashMap<String, Object> attributes)
  {
    this.attributes = attributes;
    return this;
  }
}
