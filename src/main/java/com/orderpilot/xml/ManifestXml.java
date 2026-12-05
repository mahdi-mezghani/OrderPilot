package com.orderpilot.xml;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.SchemaFactory;
import javax.xml.xpath.*;
import org.w3c.dom.Document;
import java.io.*;
public class ManifestXml {
 public static void validate(InputStream xml,InputStream xsd) throws Exception{
  var sf=SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);var schema=sf.newSchema(new StreamSource(xsd));var dbf=DocumentBuilderFactory.newInstance();dbf.setNamespaceAware(true);var db=dbf.newDocumentBuilder();var dom=db.parse(xml);schema.newValidator().validate(new javax.xml.transform.dom.DOMSource(dom));
 }
 public static String xpath(InputStream xml,String expression) throws Exception{
  DocumentBuilderFactory f=DocumentBuilderFactory.newInstance();f.setNamespaceAware(true);Document d=f.newDocumentBuilder().parse(xml);
  XPathFactory xf=XPathFactory.newInstance();XPath x=xf.newXPath();x.setNamespaceContext(new opNamespace());
  org.w3c.dom.NodeList nodes=(org.w3c.dom.NodeList)x.evaluate(expression,d,XPathConstants.NODESET);
  return nodes.getLength()==0?"":nodes.item(0).getTextContent();
 }
 private static class opNamespace implements javax.xml.namespace.NamespaceContext{
  public String getNamespaceURI(String prefix){return "op".equals(prefix)?"http://xml.orderpilot.com/shipment":XMLConstants.NULL_NS_URI;}
  public String getPrefix(String uri){return null;}public java.util.Iterator<String> getPrefixes(String uri){return java.util.Collections.emptyIterator();}
 }
 public static void main(String[] args)throws Exception{
  String path="src/main/resources/xml/shipment-manifest.xml";
  validate(new FileInputStream(path),new FileInputStream("src/main/resources/xml/shipment-manifest.xsd"));
  for(String expression:new String[]{"//op:orderReference","//op:recipient/op:name","//op:recipient/op:city","//op:codAmount","//op:shipment"})
   System.out.println(expression+" = "+xpath(new FileInputStream(path),expression));
 }
}
