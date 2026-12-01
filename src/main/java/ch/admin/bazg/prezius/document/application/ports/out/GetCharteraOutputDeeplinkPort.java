package ch.admin.bazg.prezius.document.application.ports.out;

public interface GetCharteraOutputDeeplinkPort {

    String getDocumentDeeplink(String sourceId, String documentTypeId);
}
