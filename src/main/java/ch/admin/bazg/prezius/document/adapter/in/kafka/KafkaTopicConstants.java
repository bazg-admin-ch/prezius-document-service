package ch.admin.bazg.prezius.document.adapter.in.kafka;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class KafkaTopicConstants {

    public static final String PREZIUS_ORDER_MATERIAL_SENT_TOPIC_NAME = "prezius-order-material-sent-event";
    public static final String PREZIUS_BATCH_CREATED_TOPIC_NAME = "prezius-batch-created-event";
    public static final String PREZIUS_FILE_UPLOADED_EVENT = "prezius-file-uploaded-event";
    public static final String PREZIUS_REGISTRATION_CREATED_EVENT = "prezius-registration-created-event";
    public static final String PREZIUS_REGISTRATION_UPDATED_EVENT = "prezius-registration-updated-event";
}
