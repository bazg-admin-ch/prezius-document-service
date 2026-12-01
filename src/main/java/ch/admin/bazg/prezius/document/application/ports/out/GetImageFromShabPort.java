package ch.admin.bazg.prezius.document.application.ports.out;

public interface GetImageFromShabPort {
    byte[] downloadImageAsBase64Bytes(String url);
}
