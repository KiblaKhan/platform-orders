package com.tgcs.ecp.orders.domain.valueobjects;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class CatalogItem
{
  private final String catalogId;
  private final String itemId;
  private final NLSText description;
  private final List<String> aliases;
  private final boolean quantityRequired;
  private final boolean quantityAllowed;
  private final BigDecimal minimumQuantity;
  private final BigDecimal maximumQuantity;
  private final boolean quantityChangeAllowed;
  private final UnitOfMeasure salesUnitOfMeasure;
  private final boolean priceEntryRequired;
  private final boolean priceChangeAllowed;
  private final CurrencyAmount priceChangeMinimumAmount;
  private final CurrencyAmount priceChangeMaximumAmount;
  private final boolean blockedForSale;
  private final int customerMinimumAge;
  private final int operatorMinimumAge;
  private final List<String> linkedItems;
  private final boolean depositItem;
  private final Map<String, Object> attributes;

  private CatalogItem(Builder builder)
  {
    catalogId = builder.catalogId;
    itemId = builder.itemId;
    description = builder.description;
    aliases = builder.aliases;
    quantityRequired = builder.quantityRequired;
    quantityAllowed = builder.quantityAllowed;
    minimumQuantity = builder.minimumQuantity;
    maximumQuantity = builder.maximumQuantity;
    quantityChangeAllowed = builder.quantityChangeAllowed;
    salesUnitOfMeasure = builder.salesUnitOfMeasure;
    priceEntryRequired = builder.priceEntryRequired;
    priceChangeAllowed = builder.priceChangeAllowed;
    priceChangeMinimumAmount = builder.priceChangeMinimumAmount;
    priceChangeMaximumAmount = builder.priceChangeMaximumAmount;
    blockedForSale = builder.blockedForSale;
    customerMinimumAge = builder.customerMinimumAge;
    operatorMinimumAge = builder.operatorMinimumAge;
    linkedItems = builder.linkedItems;
    depositItem = builder.depositItem;
    attributes = builder.attributes;
  }

  public static Builder newBuilder()
  {
    return new Builder();
  }

  public String getCatalogId()
  {
    return catalogId;
  }

  public String getItemId()
  {
    return itemId;
  }

  public NLSText getDescription()
  {
    return description;
  }

  public List<String> getAliases()
  {
    return Collections.unmodifiableList(aliases);
  }

  public boolean isQuantityRequired()
  {
    return quantityRequired;
  }

  public boolean isQuantityAllowed()
  {
    return quantityAllowed;
  }

  public BigDecimal getMinimumQuantity()
  {
    return minimumQuantity;
  }

  public BigDecimal getMaximumQuantity()
  {
    return maximumQuantity;
  }

  public boolean isQuantityChangeAllowed()
  {
    return quantityChangeAllowed;
  }

  public boolean isPriceEntryRequired()
  {
    return priceEntryRequired;
  }

  public UnitOfMeasure getSalesUnitOfMeasure()
  {
    return salesUnitOfMeasure;
  }

  public boolean isPriceChangeAllowed()
  {
    return priceChangeAllowed;
  }

  public CurrencyAmount getPriceChangeMinimumAmount()
  {
    return priceChangeMinimumAmount;
  }

  public CurrencyAmount getPriceChangeMaximumAmount()
  {
    return priceChangeMaximumAmount;
  }

  public boolean isBlockedForSale()
  {
    return blockedForSale;
  }

  public int getCustomerMinimumAge()
  {
    return customerMinimumAge;
  }

  public int getOperatorMinimumAge()
  {
    return operatorMinimumAge;
  }

  public List<String> getLinkedItems()
  {
    return Collections.unmodifiableList(linkedItems);
  }

  public boolean isDepositItem()
  {
    return depositItem;
  }

  public Map<String, Object> getAttributes()
  {
    return Collections.unmodifiableMap(attributes);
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

  public static final class Builder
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
    private int customerMinimumAge;
    private int operatorMinimumAge;
    private List<String> linkedItems;
    private boolean depositItem;
    private Map<String, Object> attributes;

    private Builder()
    {
      this.catalogId = "";
      this.itemId = "";
      this.description = NLSText.newBuilder().build();
      this.aliases = new ArrayList<>();
      this.quantityRequired = false;
      this.quantityAllowed = false;
      this.minimumQuantity = BigDecimal.ZERO;
      this.maximumQuantity = BigDecimal.TEN;
      this.quantityChangeAllowed = false;
      this.salesUnitOfMeasure = UnitOfMeasure.newBuilder().build();
      this.priceEntryRequired = false;
      this.priceChangeAllowed = false;
      this.priceChangeMinimumAmount = CurrencyAmount.newBuilder().build();
      this.priceChangeMaximumAmount = CurrencyAmount.newBuilder().build();
      this.blockedForSale = false;
      this.customerMinimumAge = 0;
      this.operatorMinimumAge = 0;
      this.linkedItems = new ArrayList<>();
      this.depositItem = false;
      this.attributes = new HashMap<>();
    }

    public Builder catalogId(String catalogId)
    {
      if (Objects.isNull(catalogId))
      {
        throw new IllegalArgumentException();
      }
      else
      {
        this.catalogId = catalogId;
        return this;
      }
    }

    public Builder itemId(String itemId)
    {
      if (Objects.isNull(itemId))
      {
        throw new IllegalArgumentException();
      }
      else
      {
        this.itemId = itemId;
        return this;
      }
    }

    public Builder description(NLSText description)
    {
      if (Objects.isNull(description))
      {
        throw new IllegalArgumentException();
      }
      else
      {
        this.description = description;
        return this;
      }
    }

    public Builder aliases(List<String> aliases)
    {
      if (Objects.isNull(aliases))
      {
        throw new IllegalArgumentException();
      }
      else
      {
        this.aliases = aliases;
        return this;
      }
    }

    public Builder quantityRequired(boolean quantityRequired)
    {
      this.quantityRequired = quantityRequired;
      return this;
    }

    public Builder quantityAllowed(boolean quantityAllowed)
    {
      this.quantityAllowed = quantityAllowed;
      return this;
    }

    public Builder minimumQuantity(BigDecimal minimumQuantity)
    {
      if (Objects.isNull(minimumQuantity))
      {
        throw new IllegalArgumentException();
      }
      else
      {
        this.minimumQuantity = minimumQuantity;
        return this;
      }
    }

    public Builder maximumQuantity(BigDecimal maximumQuantity)
    {
      if (Objects.isNull(maximumQuantity))
      {
        throw new IllegalArgumentException();
      }
      else
      {
        this.maximumQuantity = maximumQuantity;
        return this;
      }
    }

    public Builder quantityChangeAllowed(boolean quantityChangeAllowed)
    {
      this.quantityChangeAllowed = quantityChangeAllowed;
      return this;
    }

    public Builder salesUnitOfMeasure(UnitOfMeasure salesUnitOfMeasure)
    {
      if (Objects.isNull(salesUnitOfMeasure))
      {
        throw new IllegalArgumentException();
      }
      else
      {
        this.salesUnitOfMeasure = salesUnitOfMeasure;
        return this;
      }
    }

    public Builder priceEntryRequired(boolean priceEntryRequired)
    {
      this.priceEntryRequired = priceEntryRequired;
      return this;
    }

    public Builder priceChangeAllowed(boolean priceChangeAllowed)
    {
      this.priceChangeAllowed = priceChangeAllowed;
      return this;
    }

    public Builder priceChangeMinimumAmount(CurrencyAmount priceChangeMinimumAmount)
    {
      if (Objects.isNull(priceChangeMinimumAmount))
      {
        throw new IllegalArgumentException();
      }
      else
      {
        this.priceChangeMinimumAmount = priceChangeMinimumAmount;
        return this;
      }
    }

    public Builder priceChangeMaximumAmount(CurrencyAmount priceChangeMaximumAmount)
    {
      if (Objects.isNull(priceChangeMaximumAmount))
      {
        throw new IllegalArgumentException();
      }
      else
      {
        this.priceChangeMaximumAmount = priceChangeMaximumAmount;
        return this;
      }
    }

    public Builder blockedForSale(boolean blockedForSale)
    {
      this.blockedForSale = blockedForSale;
      return this;
    }

    public Builder customerMinimumAge(int customerMinimumAge)
    {
      this.customerMinimumAge = customerMinimumAge;
      return this;
    }

    public Builder operatorMinimumAge(int operatorMinimumAge)
    {
      this.operatorMinimumAge = operatorMinimumAge;
      return this;
    }

    public Builder linkedItems(List<String> linkedItems)
    {
      if (Objects.isNull(linkedItems))
      {
        throw new IllegalArgumentException();
      }
      else
      {
        this.linkedItems = linkedItems;
        return this;
      }
    }

    public Builder depositItem(boolean depositItem)
    {
      this.depositItem = depositItem;
      return this;
    }

    public Builder attributes(Map<String, Object> attributes)
    {
      if (Objects.isNull(attributes))
      {
        throw new IllegalArgumentException();
      }
      else
      {
        this.attributes = attributes;
        return this;
      }
    }

    public CatalogItem build()
    {
      return new CatalogItem(this);
    }
  }


}
