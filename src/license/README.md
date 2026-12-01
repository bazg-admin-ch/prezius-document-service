# Dependency license metadata

The normal Maven build checks license compliance in `validate` and generates
`THIRD-PARTY-LICENSES.md` in `generate-resources`. Both plugins and their policy
are managed by the existing jEAP parent, including the report scope and template.
The generated inventory is also bundled at
`META-INF/THIRD-PARTY-LICENSES.md` in the application artifact.

For diagnosis when the compliance check stops generation, invoke
`mvn org.codehaus.mojo:license-maven-plugin:add-third-party` directly. This still
fails on missing licenses, but writes the inventory with unknown entries.

## Generated message metadata

Message dependencies use released patches declaring Apache-2.0 in their POMs
and JAR manifests. No message-specific license overrides or compliance
exclusions are needed. Missing or unacceptable licenses still fail the build;
generated missing-license files stay under `target/`.

License values on other internal artifacts can be inherited from their parents
and are not independent publication approval.

`ch.admin.bazg.quadrel:qd-service-lib:1.0.0` is present transitively. Its resolved
Apache license metadata is inherited from `jeap-internal-spring-boot-parent:3.5.0`;
this is not separate confirmation of Quadrel publication rights. There is no npm
frontend module or embedded font file in this repository.

The shared OSS workflow also regenerates the root report after a successful
build and maintains it on the source branch. No custom report output path or
template is configured in this project.
