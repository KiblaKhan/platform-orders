package com.tgcs.ecp.orders.domain.entities;

import com.tgcs.ecp.domain.core.AbstractEntity;
import com.tgcs.ecp.domain.core.AggregateRoot;
import com.tgcs.ecp.orders.domain.ids.OrderPaymentId;
import com.tgcs.ecp.orders.domain.valueObjects.Tender;

import java.math.BigDecimal;
import java.util.HashMap;

public class OrderPayment extends AbstractEntity<OrderPaymentId> implements AggregateRoot
{
  private OrderPaymentId orderPaymentId;
  private BigDecimal authorizedAmount;
  private Tender tender;
  private boolean voided;
  private HashMap<String, Object> attributes;

  protected OrderPayment(OrderPaymentId identifier)
  {
    super(identifier);
  }

  public OrderPaymentId getOrderPaymentId()
  {
    return orderPaymentId;
  }

  public OrderPayment setOrderPaymentId(OrderPaymentId orderPaymentId)
  {
    this.orderPaymentId = orderPaymentId;
    return this;
  }

  public BigDecimal getAuthorizedAmount()
  {
    return authorizedAmount;
  }

  public OrderPayment setAuthorizedAmount(BigDecimal authorizedAmount)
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
    this.attributes = attributes;
    return this;
  }
}
