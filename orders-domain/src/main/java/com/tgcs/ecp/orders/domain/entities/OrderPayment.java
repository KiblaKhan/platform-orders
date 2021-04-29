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
    this.authorizedAmount = authorizedAmount;
    return this;
  }

  public Tender getTender()
  {
    return tender;
  }

  public OrderPayment setTender(Tender tender)
  {
    this.tender = tender;
    return this;
  }

  public boolean getVoided()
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
    this.attributes = attributes;
    return this;
  }
}
