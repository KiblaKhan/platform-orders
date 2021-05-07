package com.tgcs.ecp.orders.domain.entities;

import com.tgcs.ecp.domain.core.AbstractEntity;
import com.tgcs.ecp.orders.domain.ids.OrderPaymentId;
import com.tgcs.ecp.orders.domain.valueobjects.CurrencyAmount;
import com.tgcs.ecp.orders.domain.valueobjects.Tender;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class OrderPayment extends AbstractEntity<OrderPaymentId>
{
  private CurrencyAmount authorizedAmount;
  private Tender tender;
  private boolean voided;
  private Map<String, Object> attributes;

  public OrderPayment(OrderPaymentId id)
  {
    super(id);
    this.authorizedAmount = CurrencyAmount.newBuilder().build();
    this.tender = null;
    this.voided = false;
    this.attributes = new HashMap<>();
  }

  public CurrencyAmount getAuthorizedAmount()
  {
    return authorizedAmount;
  }

  public OrderPayment setAuthorizedAmount(CurrencyAmount authorizedAmount)
  {
    if (Objects.isNull(authorizedAmount))
    {
      throw new IllegalArgumentException();
    }
    else
    {
      this.authorizedAmount = authorizedAmount;
      return this;
    }
  }

  public Tender getTender()
  {
    return tender;
  }

  public OrderPayment setTender(Tender tender)
  {
    if (Objects.isNull(tender))
    {
      throw new IllegalArgumentException();
    }
    else
    {
      this.tender = tender;
      return this;
    }
  }

  public boolean isVoided()
  {
    return voided;
  }

  public OrderPayment setVoided(boolean voided)
  {
    this.voided = voided;
    return this;
  }

  public Map<String, Object> getAttributes()
  {
    return Collections.unmodifiableMap(attributes);
  }

  public OrderPayment setAttributes(Map<String, Object> attributes)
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
}
