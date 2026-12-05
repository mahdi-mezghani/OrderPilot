package com.orderpilot.xml;
import org.junit.jupiter.api.Test;
import java.io.*;
import static org.junit.jupiter.api.Assertions.*;
class ManifestXmlTest {
 @Test void validManifestPassesSchema(){assertDoesNotThrow(()->com.orderpilot.xml.ManifestXml.validate(get("/xml/shipment-manifest.xml"),get("/xml/shipment-manifest.xsd")));}
 @Test void invalidManifestFailsSchema(){assertThrows(Exception.class,()->com.orderpilot.xml.ManifestXml.validate(get("/xml/shipment-manifest-invalid.xml"),get("/xml/shipment-manifest.xsd")));}
 @Test void xpathExtractsRequiredManifestFields(){
  assertAll(
   ()->assertEquals("ORD-DEMO-001",com.orderpilot.xml.ManifestXml.xpath(get("/xml/shipment-manifest.xml"),"//op:orderReference")),
   ()->assertEquals("Ahmed Ben Ali",com.orderpilot.xml.ManifestXml.xpath(get("/xml/shipment-manifest.xml"),"//op:recipient/op:name")),
   ()->assertEquals("Tunis",com.orderpilot.xml.ManifestXml.xpath(get("/xml/shipment-manifest.xml"),"//op:recipient/op:city")),
   ()->assertEquals("75.500",com.orderpilot.xml.ManifestXml.xpath(get("/xml/shipment-manifest.xml"),"//op:codAmount")),
   ()->assertTrue(com.orderpilot.xml.ManifestXml.xpath(get("/xml/shipment-manifest.xml"),"//op:shipment").contains("TRK-DEMO-001")));
 }
 private InputStream get(String path){return getClass().getResourceAsStream(path);}
}
