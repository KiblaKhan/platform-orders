package com.tgcs.ecp.orders.api.client.http.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("ecp.orders.client")
public class OrdersClientProperties
{
  private String protocol = "http";
  private String address = "localhost";
  private Integer port = 8080;

  public OrdersClientProperties()
  {
  }

  public String getProtocol()
  {
    return protocol;
  }

  public void setProtocol(String protocol)
  {
    this.protocol = protocol;
  }

  public String getAddress()
  {
    return address;
  }

  public void setAddress(String address)
  {
    this.address = address;
  }

  public Integer getPort()
  {
    return port;
  }

  public void setPort(Integer port)
  {
    this.port = port;
  }

  public String getUrl()
  {
    return protocol + "://" + address + ":" + port;
  }
}
