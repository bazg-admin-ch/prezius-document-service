package ch.admin.bazg.prezius.document.generators.dto;

import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.dto.DocDto;
import org.jeasy.random.EasyRandom;
import org.jeasy.random.EasyRandomParameters;
import org.jeasy.random.FieldPredicates;
import org.springframework.stereotype.Component;

import java.util.function.Consumer;

@Component
public class DocDtoGenerator {

    private final EasyRandom randomGenerator;

    public DocDtoGenerator() {
        final EasyRandomParameters parameters = new EasyRandomParameters();
        parameters.excludeField(FieldPredicates.named("language"));
        parameters.collectionSizeRange(0, 0);
        parameters.stringLengthRange(5, 9);
        this.randomGenerator = new EasyRandom(parameters);
    }

    public DocDto generate() {
        return generate(null);
    }

    public DocDto generate(final Consumer<DocDto> docDtoConsumer) {
        final DocDto docDto = this.randomGenerator.nextObject(DocDto.class);
        if (docDtoConsumer != null) {
            docDtoConsumer.accept(docDto);
        }
        return docDto;
    }

}
