package ch.admin.bazg.prezius.document.adapter.in.kafka;

import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
interface DocumentTypeMapper {

    default DocumentType toValueObject(final String avroDocumentType) {
        if (avroDocumentType == null) {
            return null;
        }
        return DocumentType.valueOf(avroDocumentType);
    }
}
