package com.tgcs.ecp.orders.domain.entities;

import com.tgcs.ecp.domain.common.valueobjects.CurrencyAmount;
import com.tgcs.ecp.domain.core.AbstractEntity;
import com.tgcs.ecp.framework.common.exception.EcpException;
import com.tgcs.ecp.orders.domain.ids.OrderPaymentId;
import com.tgcs.ecp.orders.domain.valueobjects.Tender;
import com.tgcs.ecp.orders.text.OrdersText;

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

  private OrderPayment(Builder builder)
  {
    super(builder.orderPaymentId);
    authorizedAmount = Objects.requireNonNull(builder.authorizedAmount);
    tender = builder.tender;
    voided = builder.voided;
    attributes = builder.attributes;
  }

  public void voidPayment()
  {
    if (this.isVoided())
    {
      throw new EcpException(OrdersText.orderVoidPaymentAlreadyVoided());
    }

    this.voided = true;
  }

  public static Builder newBuilder()
  {
    return new Builder();
  }

  public CurrencyAmount getAuthorizedAmount()
  {
    return authorizedAmount;
  }

  public Tender getTender()
  {
    return tender;
  }

  public boolean isVoided()
  {
    return voided;
  }

  public Map<String, Object> getAttributes()
  {
    return Collections.unmodifiableMap(attributes);
  }

  public static final class Builder
  {
    private OrderPaymentId orderPaymentId;
    private CurrencyAmount authorizedAmount;
    private Tender tender;
    private boolean voided;
    private Map<String, Object> attributes;

    private Builder()
    {
      this.orderPaymentId = null;
      this.authorizedAmount = null;
      this.tender = null;
      this.voided = false;
      this.attributes = new HashMap<>();
    }

    public Builder orderPaymentId(String orderPaymentId)
    {
      this.orderPaymentId = new OrderPaymentId(Objects.requireNonNull(orderPaymentId));
      return this;
    }

    public Builder authorizedAmount(CurrencyAmount authorizedAmount)
    {
      this.authorizedAmount = Objects.requireNonNull(authorizedAmount);
      return this;
    }

    public Builder tender(Tender tender)
    {
      this.tender = Objects.requireNonNull(tender);
      return this;
    }

    public Builder voided(boolean voided)
    {
      this.voided = voided;
      return this;
    }

    public Builder attributes(Map<String, Object> attributes)
    {
      this.attributes = Objects.requireNonNull(attributes);
      return this;
    }

    public OrderPayment build()
    {
      return new OrderPayment(this);
    }
  }
}
