package ch.admin.bazg.prezius.document.services;

import ch.admin.bazg.prezius.document.exceptions.DocumentException;
import ch.admin.bazg.prezius.document.external.docucom.DocucomType;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBElement;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.xml.sax.SAXException;

import javax.xml.XMLConstants;
import javax.xml.namespace.QName;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;

@Slf4j
@UtilityClass
public class DocumentUtils {

    private static final String MARSHALLING_ERROR_MESSAGE = "Error marshalling of docucom object.";

    public static byte[] createXML(final DocucomType docucomType) throws DocumentException {
        try {
            final JAXBElement<DocucomType> jaxbElement =
                    new JAXBElement<>(new QName("", "docucom"),
                                      DocucomType.class, docucomType);
            final Marshaller marshaller = getMarshaller();
            final ByteArrayOutputStream xmlStream = new ByteArrayOutputStream();
            marshaller.marshal(jaxbElement, xmlStream);
            return xmlStream.toByteArray();
        } catch (final JAXBException | IOException | SAXException e) {
            log.error(MARSHALLING_ERROR_MESSAGE, e);
            throw new DocumentException(MARSHALLING_ERROR_MESSAGE);
        }
    }

    public static Marshaller getMarshaller() throws JAXBException, IOException, SAXException {
        final JAXBContext jaxbContext = JAXBContext.newInstance(DocucomType.class);
        final Marshaller marshaller = jaxbContext.createMarshaller();
        marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);
        marshaller.setProperty(Marshaller.JAXB_ENCODING, "UTF-8");
        final SchemaFactory schemaFactory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
        final Schema schema = schemaFactory.newSchema(new ClassPathResource("docucom/docucom.xsd").getURL());
        marshaller.setSchema(schema);
        return marshaller;
    }

    public static String getBase64EncodedRawDocument(final DocucomType docucomType) throws DocumentException {
        return Base64.getEncoder().encodeToString(DocumentUtils.createXML(docucomType));
    }
}