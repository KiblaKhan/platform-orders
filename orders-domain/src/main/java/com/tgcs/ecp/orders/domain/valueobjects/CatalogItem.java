package com.tgcs.ecp.orders.domain.valueobjects;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;

public class CatalogItem
{
  private String catalogId;
  private String itemId;
  private NLSText description;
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

  private static final String runtimeExeption = "Cannot set a field with a null object.";

  public CatalogItem()
  {
    this.catalogId = "";
    this.itemId = "";
    this.description = new NLSText();
    this.aliases = new ArrayList<>();
    this.quantityRequired = false;
    this.quantityAllowed = false;
    this.minimumQuantity = BigDecimal.ZERO;
    this.maximumQuantity = BigDecimal.TEN;
    this.quantityChangeAllowed = false;
    this.salesUnitOfMeasure = new UnitOfMeasure();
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
    if (catalogId != null)
    {
      this.catalogId = catalogId;
      return this;
    }
    else
    {
      throw new RuntimeException(runtimeExeption);
    }
  }

  public String getItemId()
  {
    return itemId;
  }

  public CatalogItem setItemId(String itemId)
  {
    if (itemId != null)
    {
      this.itemId = itemId;
      return this;
    }
    else
    {
      throw new RuntimeException(runtimeExeption);
    }
  }

  public NLSText getDescription()
  {
    return description;
  }

  public CatalogItem setDescription(NLSText description)
  {
    if (description != null)
    {
      this.description = description;
      return this;
    }
    else
    {
      throw new RuntimeException(runtimeExeption);
    }
  }

  public List<String> getAliases()
  {
    return aliases;
  }

  public CatalogItem setAliases(List<String> aliases)
  {
    if (aliases != null)
    {
      this.aliases = aliases;
      return this;
    }
    else
    {
      throw new RuntimeException(runtimeExeption);
    }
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
    if (minimumQuantity != null)
    {
      this.minimumQuantity = minimumQuantity;
      return this;
    }
    else
    {
      throw new RuntimeException(runtimeExeption);
    }
  }

  public BigDecimal getMaximumQuantity()
  {
    return maximumQuantity;
  }

  public CatalogItem setMaximumQuantity(BigDecimal maximumQuantity)
  {
    if (maximumQuantity != null)
    {
      this.maximumQuantity = maximumQuantity;
      return this;
    }
    else
    {
      throw new RuntimeException(runtimeExeption);
    }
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
    if (salesUnitOfMeasure != null)
    {
      this.salesUnitOfMeasure = salesUnitOfMeasure;
      return this;
    }
    else
    {
      throw new RuntimeException(runtimeExeption);
    }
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
    if (priceChangeMinimumAmount != null)
    {
      this.priceChangeMinimumAmount = priceChangeMinimumAmount;
      return this;
    }
    else
    {
      throw new RuntimeException(runtimeExeption);
    }
  }

  public CurrencyAmount getPriceChangeMaximumAmount()
  {
    return priceChangeMaximumAmount;
  }

  public CatalogItem setPriceChangeMaximumAmount(CurrencyAmount priceChangeMaximumAmount)
  {
    if (priceChangeMaximumAmount != null)
    {
      this.priceChangeMaximumAmount = priceChangeMaximumAmount;
      return this;
    }
    else
    {
      throw new RuntimeException(runtimeExeption);
    }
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
    if (customerMinimumAge != null)
    {
      this.customerMinimumAge = customerMinimumAge;
      return this;
    }
    else
    {
      throw new RuntimeException(runtimeExeption);
    }
  }

  public BigDecimal getOperatorMinimumAge()
  {
    return operatorMinimumAge;
  }

  public CatalogItem setOperatorMinimumAge(BigDecimal operatorMinimumAge)
  {
    if (operatorMinimumAge != null)
    {
      this.operatorMinimumAge = operatorMinimumAge;
      return this;
    }
    else
    {
      throw new RuntimeException(runtimeExeption);
    }
  }

  public List<String> getLinkedItems()
  {
    return linkedItems;
  }

  public CatalogItem setLinkedItems(List<String> linkedItems)
  {
    if (linkedItems != null)
    {
      this.linkedItems = linkedItems;
      return this;
    }
    else
    {
      throw new RuntimeException(runtimeExeption);
    }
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
    if (attributes != null)
    {
      this.attributes = attributes;
      return this;
    }
    else
    {
      throw new RuntimeException(runtimeExeption);
    }
  }

  @Override
  public boolean equals(Object o)
  {
    if (this == o)
    {
      return true;
    }
    if (o == null || getClass() != o.getClass())
    {
      return false;
    }
    CatalogItem totals = (CatalogItem) o;

    return Objects.equals(this.catalogId, totals.catalogId) &&
           Objects.equals(this.itemId, totals.itemId) &&
           Objects.equals(this.description, totals.description) &&
           Objects.equals(this.aliases, totals.aliases) &&
           Objects.equals(this.quantityRequired, totals.quantityRequired) &&
           Objects.equals(this.quantityRequired, totals.quantityAllowed) &&
           Objects.equals(this.minimumQuantity, totals.minimumQuantity) &&
           Objects.equals(this.maximumQuantity, totals.maximumQuantity) &&
           Objects.equals(this.quantityChangeAllowed, totals.quantityChangeAllowed) &&
           Objects.equals(this.salesUnitOfMeasure, totals.salesUnitOfMeasure) &&
           Objects.equals(this.priceEntryRequired, totals.priceEntryRequired) &&
           Objects.equals(this.priceChangeAllowed, totals.priceChangeAllowed) &&
           Objects.equals(this.priceChangeMinimumAmount, totals.priceChangeMinimumAmount) &&
           Objects.equals(this.priceChangeMaximumAmount, totals.priceChangeMaximumAmount) &&
           Objects.equals(this.blockedForSale, totals.blockedForSale) &&
           Objects.equals(this.customerMinimumAge, totals.customerMinimumAge) &&
           Objects.equals(this.operatorMinimumAge, totals.operatorMinimumAge) &&
           Objects.equals(this.linkedItems, totals.linkedItems) &&
           Objects.equals(this.depositItem, totals.depositItem) &&
           Objects.equals(this.attributes, totals.attributes);
  }

  @Override
  public int hashCode()
  {
    return Objects.hash(catalogId, itemId, description, aliases, quantityRequired, quantityRequired, minimumQuantity,
            maximumQuantity, quantityChangeAllowed, salesUnitOfMeasure, priceEntryRequired, priceChangeAllowed,
            priceChangeMinimumAmount, priceChangeMaximumAmount, blockedForSale, customerMinimumAge, operatorMinimumAge,
            linkedItems, depositItem, attributes);
  }


}
