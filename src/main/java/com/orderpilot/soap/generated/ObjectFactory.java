
package com.orderpilot.soap.generated;

import javax.xml.namespace.QName;
import jakarta.xml.bind.JAXBElement;
import jakarta.xml.bind.annotation.XmlElementDecl;
import jakarta.xml.bind.annotation.XmlRegistry;


/**
 * This object contains factory methods for each 
 * Java content interface and Java element interface 
 * generated in the com.orderpilot.soap.generated package. 
 * <p>An ObjectFactory allows you to programmatically 
 * construct new instances of the Java representation 
 * for XML content. The Java representation of XML 
 * content can consist of schema derived interfaces 
 * and classes representing the binding of schema 
 * type definitions, element declarations and model 
 * groups.  Factory methods for each of these are 
 * provided in this class.
 * 
 */
@XmlRegistry
public class ObjectFactory {

    private static final QName _BookShipment_QNAME = new QName("http://soap.orderpilot.com/shipping", "bookShipment");
    private static final QName _BookShipmentResponse_QNAME = new QName("http://soap.orderpilot.com/shipping", "bookShipmentResponse");
    private static final QName _GetShipmentStatus_QNAME = new QName("http://soap.orderpilot.com/shipping", "getShipmentStatus");
    private static final QName _GetShipmentStatusResponse_QNAME = new QName("http://soap.orderpilot.com/shipping", "getShipmentStatusResponse");

    /**
     * Create a new ObjectFactory that can be used to create new instances of schema derived classes for package: com.orderpilot.soap.generated
     * 
     */
    public ObjectFactory() {
    }

    /**
     * Create an instance of {@link BookShipment }
     * 
     * @return
     *     the new instance of {@link BookShipment }
     */
    public BookShipment createBookShipment() {
        return new BookShipment();
    }

    /**
     * Create an instance of {@link BookShipmentResponse }
     * 
     * @return
     *     the new instance of {@link BookShipmentResponse }
     */
    public BookShipmentResponse createBookShipmentResponse() {
        return new BookShipmentResponse();
    }

    /**
     * Create an instance of {@link GetShipmentStatus }
     * 
     * @return
     *     the new instance of {@link GetShipmentStatus }
     */
    public GetShipmentStatus createGetShipmentStatus() {
        return new GetShipmentStatus();
    }

    /**
     * Create an instance of {@link GetShipmentStatusResponse }
     * 
     * @return
     *     the new instance of {@link GetShipmentStatusResponse }
     */
    public GetShipmentStatusResponse createGetShipmentStatusResponse() {
        return new GetShipmentStatusResponse();
    }

    /**
     * Create an instance of {@link ShipmentStatusResponse }
     * 
     * @return
     *     the new instance of {@link ShipmentStatusResponse }
     */
    public ShipmentStatusResponse createShipmentStatusResponse() {
        return new ShipmentStatusResponse();
    }

    /**
     * Create an instance of {@link ShipmentResponse }
     * 
     * @return
     *     the new instance of {@link ShipmentResponse }
     */
    public ShipmentResponse createShipmentResponse() {
        return new ShipmentResponse();
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link BookShipment }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link BookShipment }{@code >}
     */
    @XmlElementDecl(namespace = "http://soap.orderpilot.com/shipping", name = "bookShipment")
    public JAXBElement<BookShipment> createBookShipment(BookShipment value) {
        return new JAXBElement<>(_BookShipment_QNAME, BookShipment.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link BookShipmentResponse }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link BookShipmentResponse }{@code >}
     */
    @XmlElementDecl(namespace = "http://soap.orderpilot.com/shipping", name = "bookShipmentResponse")
    public JAXBElement<BookShipmentResponse> createBookShipmentResponse(BookShipmentResponse value) {
        return new JAXBElement<>(_BookShipmentResponse_QNAME, BookShipmentResponse.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link GetShipmentStatus }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link GetShipmentStatus }{@code >}
     */
    @XmlElementDecl(namespace = "http://soap.orderpilot.com/shipping", name = "getShipmentStatus")
    public JAXBElement<GetShipmentStatus> createGetShipmentStatus(GetShipmentStatus value) {
        return new JAXBElement<>(_GetShipmentStatus_QNAME, GetShipmentStatus.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link GetShipmentStatusResponse }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link GetShipmentStatusResponse }{@code >}
     */
    @XmlElementDecl(namespace = "http://soap.orderpilot.com/shipping", name = "getShipmentStatusResponse")
    public JAXBElement<GetShipmentStatusResponse> createGetShipmentStatusResponse(GetShipmentStatusResponse value) {
        return new JAXBElement<>(_GetShipmentStatusResponse_QNAME, GetShipmentStatusResponse.class, null, value);
    }

}
