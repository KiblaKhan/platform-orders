package com.tgcs.ecp.orders.domain.entities;

import com.tgcs.ecp.domain.core.AbstractEntity;
import com.tgcs.ecp.orders.domain.ids.OrderPaymentId;
import com.tgcs.ecp.orders.domain.valueobjects.CurrencyAmount;
import com.tgcs.ecp.orders.domain.valueobjects.Tender;

import java.util.HashMap;

public class OrderPayment extends AbstractEntity<OrderPaymentId>
{
  private CurrencyAmount authorizedAmount;
  private Tender tender;
  private boolean voided;
  private HashMap<String, Object> attributes;

  private static final String runtimeExeption = "Cannot set a field with a null object.";

  public OrderPayment(OrderPaymentId id)
  {
    super(id);
    this.authorizedAmount = new CurrencyAmount();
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
    if (authorizedAmount != null)
    {
      this.authorizedAmount = authorizedAmount;
      return this;
    }
    else
    {
      throw new RuntimeException(runtimeExeption);
    }
  }

  public Tender getTender()
  {
    return tender;
  }

  public OrderPayment setTender(Tender tender)
  {
    if (tender != null)
    {
      this.tender = tender;
      return this;
    }
    else
    {
      throw new RuntimeException(runtimeExeption);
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

  public HashMap<String, Object> getAttributes()
  {
    return attributes;
  }

  public OrderPayment setAttributes(HashMap<String, Object> attributes)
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
}
