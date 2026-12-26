# Changelog

## [3.52.1](https://github.com/yschimke/compose-preview-contracts/compare/v3.52.0...v3.52.1) (2026-12-26)


### Bug Fixes

* build every published library for Kotlin 2.2 ([#272](https://github.com/yschimke/compose-preview-contracts/issues/272)) ([5c77f32](https://github.com/yschimke/compose-preview-contracts/commit/5c77f326c605b4f01e46e62eeddb9e41e655056e))

## [3.52.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.51.0...v3.52.0) (2026-12-17)


### Features

* **component-catalog:** record that a composable is a member of an object ([#268](https://github.com/yschimke/compose-preview-contracts/issues/268)) ([5cb2803](https://github.com/yschimke/compose-preview-contracts/commit/5cb2803c45f0f63331b8147c1144ea191824dd67))

## [3.51.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.50.0...v3.51.0) (2026-12-16)


### Features

* **agent-grants:** add the ui-builder-admin-repair capability ([#266](https://github.com/yschimke/compose-preview-contracts/issues/266)) ([d165502](https://github.com/yschimke/compose-preview-contracts/commit/d1655024115a059937b4f79d9650f9e4f0421fc1))

## [3.50.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.49.1...v3.50.0) (2026-12-16)


### Features

* **agent-grants:** add the ui-builder-repair capability ([#263](https://github.com/yschimke/compose-preview-contracts/issues/263)) ([4fcf7b5](https://github.com/yschimke/compose-preview-contracts/commit/4fcf7b5787760d7f036770fcfd7fa7c0309b7914))

## [3.49.1](https://github.com/yschimke/compose-preview-contracts/compare/v3.49.0...v3.49.1) (2026-12-14)


### Bug Fixes

* **build:** build with Kotlin 2.4 so 2.4 consumers can read the Wasm klibs ([#261](https://github.com/yschimke/compose-preview-contracts/issues/261)) ([5343169](https://github.com/yschimke/compose-preview-contracts/commit/534316995137b2f737f3313b3e4d0e52b91a41b2))

## [3.49.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.48.0...v3.49.0) (2026-12-14)


### Features

* **catalog:** carry a catalog's Remote JSON recipes on the policy and statusSemantics ([#260](https://github.com/yschimke/compose-preview-contracts/issues/260)) ([c877a8f](https://github.com/yschimke/compose-preview-contracts/commit/c877a8ff40044f9d0e7208663e3c52dcd0883cf0))


### Bug Fixes

* **deps:** update kotlin to v2.5.0 ([#251](https://github.com/yschimke/compose-preview-contracts/issues/251)) ([9f4e136](https://github.com/yschimke/compose-preview-contracts/commit/9f4e136dc04217465542c360ec4d9605c4d66696))

## [3.48.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.47.0...v3.48.0) (2026-11-29)


### Features

* **daemon-protocol:** add optional jvmTarget to BtaCompileConfig ([#246](https://github.com/yschimke/compose-preview-contracts/issues/246)) ([49c2d4a](https://github.com/yschimke/compose-preview-contracts/commit/49c2d4af818119c1bf3e47047fa293c8bd27f9c9))


### Bug Fixes

* **common-io:** tag classpath argfiles with PID and sweep stale files ([#247](https://github.com/yschimke/compose-preview-contracts/issues/247)) ([1fd4325](https://github.com/yschimke/compose-preview-contracts/commit/1fd4325c708c2ebd6487f24186bf510afb137c01))
* **deps:** update dependency com.ncorti.ktfmt.gradle:com.ncorti.ktfmt.gradle.gradle.plugin to v0.29.0 ([#250](https://github.com/yschimke/compose-preview-contracts/issues/250)) ([9e6b808](https://github.com/yschimke/compose-preview-contracts/commit/9e6b80885d00b5d88deea538937bcd4b8b7211f7))

## [3.47.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.46.0...v3.47.0) (2026-11-24)


### Features

* **catalog:** type the catalog-read level-2 routes the server added ([#240](https://github.com/yschimke/compose-preview-contracts/issues/240)) ([f0cd1ed](https://github.com/yschimke/compose-preview-contracts/commit/f0cd1ed1ed909b709b662f3eebdac2ebb2724b8f))

## [3.46.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.45.0...v3.46.0) (2026-11-22)


### Features

* add deployment-protocol (deployable endpoints, release manifest, session whoami) ([#236](https://github.com/yschimke/compose-preview-contracts/issues/236)) ([289328f](https://github.com/yschimke/compose-preview-contracts/commit/289328ffdb03932d084525a63a66feb526d542eb))
* **catalog:** type the catalog read API the hosted MCP reads ([#239](https://github.com/yschimke/compose-preview-contracts/issues/239)) ([024661b](https://github.com/yschimke/compose-preview-contracts/commit/024661ba9e0c839c589f55a48af5aeb59713e524))
* **ui-builder:** type the HTTP routes ha-designs calls ([#238](https://github.com/yschimke/compose-preview-contracts/issues/238)) ([3fe57b3](https://github.com/yschimke/compose-preview-contracts/commit/3fe57b3f1b51700b07bbfce10bf90495d35747e6))

## [3.45.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.44.0...v3.45.0) (2026-11-20)


### Features

* **ui-builder:** add the Kobento component JSON export format ([#232](https://github.com/yschimke/compose-preview-contracts/issues/232)) ([e485668](https://github.com/yschimke/compose-preview-contracts/commit/e4856680d0e171019288388087581b5e302d3ae2))

## [3.44.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.43.0...v3.44.0) (2026-11-19)


### Features

* **agent-grant-protocol:** add the ui-builder-publish capability ([#230](https://github.com/yschimke/compose-preview-contracts/issues/230)) ([9078065](https://github.com/yschimke/compose-preview-contracts/commit/90780656df8c96eb0331120a4679012e1a4ed683))
* **ui-builder-protocol:** put the environment change commands on Builders ([#229](https://github.com/yschimke/compose-preview-contracts/issues/229)) ([bcbc2f0](https://github.com/yschimke/compose-preview-contracts/commit/bcbc2f0a2205974303288c86d20019056562171f))
* **ui-builder-protocol:** watch face export formats and a WFF version on the environment ([#227](https://github.com/yschimke/compose-preview-contracts/issues/227)) ([d6a0ad2](https://github.com/yschimke/compose-preview-contracts/commit/d6a0ad23cb3b4916b3eb1faa5f70fd5a3152d695))

## [3.43.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.42.0...v3.43.0) (2026-11-12)


### Features

* **protocol:** RemoteDocumentCasesV1, a file of Remote Compose documents to render with their data ([#223](https://github.com/yschimke/compose-preview-contracts/issues/223)) ([f5e5cba](https://github.com/yschimke/compose-preview-contracts/commit/f5e5cba15fbf51ed91cd798c8ab5b6a1511bde66))


### Bug Fixes

* **deps:** update dependency org.jetbrains.kotlinx:kotlinx-serialization-json to v1.13.0 ([#224](https://github.com/yschimke/compose-preview-contracts/issues/224)) ([5419a78](https://github.com/yschimke/compose-preview-contracts/commit/5419a78430aef4a7c5a270d05927eabee5afc154))

## [3.42.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.41.0...v3.42.0) (2026-11-07)


### Features

* **ui-builder-protocol:** name a host input's persistence ([#220](https://github.com/yschimke/compose-preview-contracts/issues/220)) ([ae8d297](https://github.com/yschimke/compose-preview-contracts/commit/ae8d297a4e9681b0468a1ea83be61e1685303afd))

## [3.41.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.40.0...v3.41.0) (2026-11-07)


### Features

* **ui-builder-protocol:** add host logic to the design document ([#218](https://github.com/yschimke/compose-preview-contracts/issues/218)) ([4b750bc](https://github.com/yschimke/compose-preview-contracts/commit/4b750bcc957367804dfffeae254869bfae8ea868))

## [3.40.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.39.1...v3.40.0) (2026-11-07)


### Features

* carry a catalog's new-design device ([#217](https://github.com/yschimke/compose-preview-contracts/issues/217)) ([7ec7085](https://github.com/yschimke/compose-preview-contracts/commit/7ec70855ae980a11918b0dc52ae594c2e8cc6811))
* **ui-builder-protocol:** add HostActionV1, an action that hands an event to the host ([#216](https://github.com/yschimke/compose-preview-contracts/issues/216)) ([f18b695](https://github.com/yschimke/compose-preview-contracts/commit/f18b695261fdd9fdae6547d768d907382585db67))


### Bug Fixes

* **deps:** update dependency com.ncorti.ktfmt.gradle:com.ncorti.ktfmt.gradle.gradle.plugin to v0.28.0 ([#213](https://github.com/yschimke/compose-preview-contracts/issues/213)) ([7cd5147](https://github.com/yschimke/compose-preview-contracts/commit/7cd51478bfed3036cac000889a1aa66c6800faff))

## [3.39.1](https://github.com/yschimke/compose-preview-contracts/compare/v3.39.0...v3.39.1) (2026-10-28)


### Bug Fixes

* **deps:** update dependency com.android.tools.build:gradle to v9.5.0 ([#208](https://github.com/yschimke/compose-preview-contracts/issues/208)) ([79612d0](https://github.com/yschimke/compose-preview-contracts/commit/79612d057f60c2bb19afb7987b398e7d1e08adc8))

## [3.39.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.38.0...v3.39.0) (2026-10-23)


### Features

* **daemon-protocol:** add the compileWarmUp request ([#202](https://github.com/yschimke/compose-preview-contracts/issues/202)) ([7765fc6](https://github.com/yschimke/compose-preview-contracts/commit/7765fc6ab04fe509affc9c927c36f1862f532a3b))

## [3.38.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.37.0...v3.38.0) (2026-10-22)


### Features

* describe a module's source dirs in the daemon launch descriptor ([#200](https://github.com/yschimke/compose-preview-contracts/issues/200)) ([ab1ecab](https://github.com/yschimke/compose-preview-contracts/commit/ab1ecab046f5fe15c27f6b269575fe24f91d2a78))


### Bug Fixes

* **deps:** update dependency org.jetbrains.kotlinx:kotlinx-serialization-json to v1.12.0 ([#197](https://github.com/yschimke/compose-preview-contracts/issues/197)) ([3420a43](https://github.com/yschimke/compose-preview-contracts/commit/3420a4351266e10eeb66d6d361738fe879496302))

## [3.37.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.36.0...v3.37.0) (2026-10-19)


### Features

* **daemon-protocol:** early initialize and bootProgress notifications ([#195](https://github.com/yschimke/compose-preview-contracts/issues/195)) ([90f9217](https://github.com/yschimke/compose-preview-contracts/commit/90f9217c1799cb08ef5ff1f8719162b2921a3eb8))


### Bug Fixes

* **screen-document:** keep composite builds compatible with Java 17 ([#193](https://github.com/yschimke/compose-preview-contracts/issues/193)) ([b06790e](https://github.com/yschimke/compose-preview-contracts/commit/b06790e3b26515011b9aa91ff823211181c3e748))

## [3.36.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.35.0...v3.36.0) (2026-10-17)


### Features

* **ui-builder:** share published template document envelopes ([#191](https://github.com/yschimke/compose-preview-contracts/issues/191)) ([40e77f1](https://github.com/yschimke/compose-preview-contracts/commit/40e77f13f72e335fc56b1b72c36c7ab60026f52b))

## [3.35.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.34.0...v3.35.0) (2026-10-15)


### Features

* build artifacts name the build target that produced each runtime jar ([#189](https://github.com/yschimke/compose-preview-contracts/issues/189)) ([1672676](https://github.com/yschimke/compose-preview-contracts/commit/16726761c400245584d7604045c7bba51d123664))

## [3.34.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.33.0...v3.34.0) (2026-10-15)


### Features

* add the ui-builder-destructive agent-grant capability ([#187](https://github.com/yschimke/compose-preview-contracts/issues/187)) ([6523597](https://github.com/yschimke/compose-preview-contracts/commit/6523597c2ee8e769951b1a15660aff0ed13c1d93))

## [3.33.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.32.0...v3.33.0) (2026-10-15)


### Features

* **build-artifacts:** record the inputs an Android resource APK was linked from ([#185](https://github.com/yschimke/compose-preview-contracts/issues/185)) ([0b16cdc](https://github.com/yschimke/compose-preview-contracts/commit/0b16cdca00c628dad131811b54dc3bdc55678182))

## [3.32.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.31.0...v3.32.0) (2026-10-14)


### Features

* add build-artifacts-protocol for non-Gradle build integrations ([#181](https://github.com/yschimke/compose-preview-contracts/issues/181)) ([5a99fed](https://github.com/yschimke/compose-preview-contracts/commit/5a99fed872edcb1d00425d29a96c7c8644f6956d))

## [3.31.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.30.0...v3.31.0) (2026-10-13)


### Features

* **ui-builder-protocol:** carry a catalog's new-design description and primary flag ([#180](https://github.com/yschimke/compose-preview-contracts/issues/180)) ([c7e7580](https://github.com/yschimke/compose-preview-contracts/commit/c7e758001c68c171823c7bd5cf4ad082adfa5fc1))


### Bug Fixes

* **deps:** update kotlin to v2.4.21 ([#177](https://github.com/yschimke/compose-preview-contracts/issues/177)) ([4868cb0](https://github.com/yschimke/compose-preview-contracts/commit/4868cb0b194ce4746500094d1e52775e10f1a771))

## [3.30.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.29.0...v3.30.0) (2026-10-11)


### Features

* **catalog:** a component record carries every overload of its callable ([#172](https://github.com/yschimke/compose-preview-contracts/issues/172)) ([3cbe90f](https://github.com/yschimke/compose-preview-contracts/commit/3cbe90f70b81c4dc58846ef8ce9e592ac424cf0b))
* **screen:** attest a list item's scope, and read it and template locals from a screen value ([#174](https://github.com/yschimke/compose-preview-contracts/issues/174)) ([b69ccb1](https://github.com/yschimke/compose-preview-contracts/commit/b69ccb15f7bcff021b69db804b8d9317c69643a9))


### Bug Fixes

* **screen:** build the new scope and local reads, so a later field is not an ABI break ([#175](https://github.com/yschimke/compose-preview-contracts/issues/175)) ([057abf8](https://github.com/yschimke/compose-preview-contracts/commit/057abf842dab7a1b07ed3cdaf0362820d0a593ba))

## [3.29.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.28.0...v3.29.0) (2026-10-11)


### Features

* **catalog:** carry a component's export projection on the authored and published policy ([#170](https://github.com/yschimke/compose-preview-contracts/issues/170)) ([3051b71](https://github.com/yschimke/compose-preview-contracts/commit/3051b71c070ecb9492d00cf8e5ebb10ee5e103f9))

## [3.28.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.27.0...v3.28.0) (2026-10-11)


### Features

* **daemon-protocol:** declare daemon-launch.json's btaCompile block and schema version ([#167](https://github.com/yschimke/compose-preview-contracts/issues/167)) ([36343ee](https://github.com/yschimke/compose-preview-contracts/commit/36343ee074c09ea053662bf075e14be1d6e204c6))

## [3.27.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.26.0...v3.27.0) (2026-10-10)


### Features

* **component-catalog-protocol:** carry a catalog's designTokens on the policy and the published semantics ([#165](https://github.com/yschimke/compose-preview-contracts/issues/165)) ([1ef69a2](https://github.com/yschimke/compose-preview-contracts/commit/1ef69a20dbed16407da74bc5fbd13b711b19d0a4))

## [3.26.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.25.0...v3.26.0) (2026-10-10)


### Features

* **design-guidelines-protocol:** catalog guidelines can include a pinned rule pack ([#162](https://github.com/yschimke/compose-preview-contracts/issues/162)) ([304f686](https://github.com/yschimke/compose-preview-contracts/commit/304f686f825bdbb3348e48fd11037f79a2e6e750))

## [3.25.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.24.0...v3.25.0) (2026-10-10)


### Features

* **component-catalog-protocol:** a record component's policy can state its shelf role ([#161](https://github.com/yschimke/compose-preview-contracts/issues/161)) ([f62a8b3](https://github.com/yschimke/compose-preview-contracts/commit/f62a8b3ebb6020332442566666cafb941e1e8c8a))


### Bug Fixes

* review findings on the ui-builder and design-guidelines contracts ([#159](https://github.com/yschimke/compose-preview-contracts/issues/159)) ([aa68e87](https://github.com/yschimke/compose-preview-contracts/commit/aa68e87fe4f697af2539bd656adba1578dd1b627))

## [3.24.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.23.1...v3.24.0) (2026-10-09)


### Features

* **design-guidelines-protocol:** a verdict can point at a region of a picture, for overlays ([#157](https://github.com/yschimke/compose-preview-contracts/issues/157)) ([eaded32](https://github.com/yschimke/compose-preview-contracts/commit/eaded32539a75f61c79233c910157c4a24ceb9e4))

## [3.23.1](https://github.com/yschimke/compose-preview-contracts/compare/v3.23.0...v3.23.1) (2026-10-09)


### Bug Fixes

* **ci:** tag the released commit, not the pushing commit ([#154](https://github.com/yschimke/compose-preview-contracts/issues/154)) ([66c0746](https://github.com/yschimke/compose-preview-contracts/commit/66c0746d585de918dc0afd3af4c32666271b1616))
* **release:** check every published module's POM, with or without a publish plan ([#155](https://github.com/yschimke/compose-preview-contracts/issues/155)) ([6256a99](https://github.com/yschimke/compose-preview-contracts/commit/6256a99e072e24c7f582d70604d2937b9ce8345e))

## [3.23.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.22.0...v3.23.0) (2026-10-09)


### Features

* **design-guidelines-protocol:** one request can judge many previews ([#151](https://github.com/yschimke/compose-preview-contracts/issues/151)) ([ed4d634](https://github.com/yschimke/compose-preview-contracts/commit/ed4d63422c902b85128852df801f0c5356d1e53f))
* **design-guidelines-protocol:** record the model that answered and how a router chose it ([#152](https://github.com/yschimke/compose-preview-contracts/issues/152)) ([7a87c1e](https://github.com/yschimke/compose-preview-contracts/commit/7a87c1e1614c8ae9d62248daa62b35bdb8d39b29))
* **design-guidelines-protocol:** the design guideline shapes, for every host that checks guidelines ([#149](https://github.com/yschimke/compose-preview-contracts/issues/149)) ([395f722](https://github.com/yschimke/compose-preview-contracts/commit/395f722768e970f8d9e453a1ee1799069601301c))

## [3.22.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.21.0...v3.22.0) (2026-10-09)


### Features

* **ui-builder-protocol:** a design can name the Remote Compose profile it targets ([#147](https://github.com/yschimke/compose-preview-contracts/issues/147)) ([6057b39](https://github.com/yschimke/compose-preview-contracts/commit/6057b39de3c8cd4769c124941313bc7975b7a83a))

## [3.21.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.20.0...v3.21.0) (2026-10-09)


### Features

* **protocol:** let a RemoteComposeOverride carry the document to replay ([#145](https://github.com/yschimke/compose-preview-contracts/issues/145)) ([090e24b](https://github.com/yschimke/compose-preview-contracts/commit/090e24bf4a964916bf6643bcd12699fcc368fc29))

## [3.20.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.19.0...v3.20.0) (2026-10-07)


### Features

* **ui-builder:** computed values and Remote modifier calls on the wire ([#141](https://github.com/yschimke/compose-preview-contracts/issues/141)) ([a25d9cb](https://github.com/yschimke/compose-preview-contracts/commit/a25d9cb77f44d0ab298f3c99b17d81cb4f40a53b))

## [3.19.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.18.0...v3.19.0) (2026-10-05)


### Features

* **protocol:** declare nullable reads and keyed component lists ([#139](https://github.com/yschimke/compose-preview-contracts/issues/139)) ([1e9ee4f](https://github.com/yschimke/compose-preview-contracts/commit/1e9ee4f12bcd5f86881c63b94de4716106e4b161))

## [3.18.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.17.0...v3.18.0) (2026-10-05)


### Features

* **protocol:** define versioned production UID contracts ([#137](https://github.com/yschimke/compose-preview-contracts/issues/137)) ([59d8745](https://github.com/yschimke/compose-preview-contracts/commit/59d87459016d4e5ab38ff7b439bbac43175c85fd))

## [3.17.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.16.0...v3.17.0) (2026-10-02)


### Features

* **ui-builder-protocol:** setComponentArguments mutation ([#133](https://github.com/yschimke/compose-preview-contracts/issues/133)) ([7fe1c19](https://github.com/yschimke/compose-preview-contracts/commit/7fe1c199444246c2431c4fcc761e905d23fdb515))

## [3.16.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.15.0...v3.16.0) (2026-10-02)


### Features

* **ui-builder-protocol:** DesignCommandV1 carries the revision its author saw ([#131](https://github.com/yschimke/compose-preview-contracts/issues/131)) ([ebef86c](https://github.com/yschimke/compose-preview-contracts/commit/ebef86c8645c4f13a6099312acd161b6f064c52c))

## [3.15.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.14.0...v3.15.0) (2026-10-01)


### Features

* **daemon-protocol:** name a Remote Compose player by id ([#129](https://github.com/yschimke/compose-preview-contracts/issues/129)) ([e254776](https://github.com/yschimke/compose-preview-contracts/commit/e254776e8e4fd884a827bf4a161ef38bba869064))

## [3.14.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.13.1...v3.14.0) (2026-10-01)


### Features

* **daemon-protocol:** add renderFinished.workTrace, the work one render did ([#128](https://github.com/yschimke/compose-preview-contracts/issues/128)) ([e41ec85](https://github.com/yschimke/compose-preview-contracts/commit/e41ec856625781aa8e1bcc0178d2e58e18edd818))
* **ui-builder-protocol:** builders for evolving types and an ABI-superset CI guard ([#126](https://github.com/yschimke/compose-preview-contracts/issues/126)) ([94531b0](https://github.com/yschimke/compose-preview-contracts/commit/94531b0f778120f3607f9328e6611f7ad1fe0f81))

## [3.13.1](https://github.com/yschimke/compose-preview-contracts/compare/v3.13.0...v3.13.1) (2026-09-30)


### Bug Fixes

* **ui-builder-protocol:** restore binary compatibility broken by 3.13.0 ([#124](https://github.com/yschimke/compose-preview-contracts/issues/124)) ([feacdaa](https://github.com/yschimke/compose-preview-contracts/commit/feacdaaf1c76f798872c517b8b7b9f92eedca24f))

## [3.13.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.12.0...v3.13.0) (2026-09-30)


### Features

* **ui-builder-protocol:** add a setTitle mutation ([#119](https://github.com/yschimke/compose-preview-contracts/issues/119)) ([b4ecec7](https://github.com/yschimke/compose-preview-contracts/commit/b4ecec7b1ef0777b679599bd25d6a27a8e0abbc7))
* **ui-builder-protocol:** asset provenance and quota, and a conflict explanation ([#122](https://github.com/yschimke/compose-preview-contracts/issues/122)) ([aaf5736](https://github.com/yschimke/compose-preview-contracts/commit/aaf5736be4ef5100a37bca48e1c5cbaca298288a))
* **ui-builder-protocol:** publish JSON Schemas for the design document and mutations ([#121](https://github.com/yschimke/compose-preview-contracts/issues/121)) ([f2dc903](https://github.com/yschimke/compose-preview-contracts/commit/f2dc9032b2829b3b15fa5241a6b7231fc4ffa89a))


### Reverts

* **ui-builder-protocol:** remove the setTitle mutation ([#123](https://github.com/yschimke/compose-preview-contracts/issues/123)) ([201610d](https://github.com/yschimke/compose-preview-contracts/commit/201610d1830eb2db3c7224a86da90a7faef8e12a))

## [3.12.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.11.0...v3.12.0) (2026-09-26)


### Features

* **ui-builder-protocol:** add design home contract ([#116](https://github.com/yschimke/compose-preview-contracts/issues/116)) ([87257eb](https://github.com/yschimke/compose-preview-contracts/commit/87257ebe8d7974f85c4196b2d76b3817b034cc29))

## [3.11.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.10.0...v3.11.0) (2026-09-25)


### Features

* **screen-document:** name a slot lambda's parameter and read it ([#115](https://github.com/yschimke/compose-preview-contracts/issues/115)) ([40bfa54](https://github.com/yschimke/compose-preview-contracts/commit/40bfa5403e76fb18cebf23e9fb5ce8a6ff2fd231))


### Bug Fixes

* **release:** narrow the publish plan's shared-input rule and test the empty plan ([#112](https://github.com/yschimke/compose-preview-contracts/issues/112)) ([f8bdddc](https://github.com/yschimke/compose-preview-contracts/commit/f8bdddcc5833f161a51b27e164b5056139defe18))
* **release:** treat a same-version Kotlin plugin with a different qualifier as newer ([#114](https://github.com/yschimke/compose-preview-contracts/issues/114)) ([b1d51c2](https://github.com/yschimke/compose-preview-contracts/commit/b1d51c2a2dae61256c2c0c07045560115b9335a1))

## [3.10.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.9.0...v3.10.0) (2026-09-24)


### Features

* let a chain link read or call a member of its receiver ([#108](https://github.com/yschimke/compose-preview-contracts/issues/108)) ([f0ae89d](https://github.com/yschimke/compose-preview-contracts/commit/f0ae89d1212aa0d7d37965525af720843216b607))

## [3.9.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.8.0...v3.9.0) (2026-09-22)


### Features

* version runtime implementation metadata ([#104](https://github.com/yschimke/compose-preview-contracts/issues/104)) ([b0e3975](https://github.com/yschimke/compose-preview-contracts/commit/b0e397577f5429152d6b83091cc5ca0b8c56f233))

## [3.8.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.7.0...v3.8.0) (2026-09-22)


### Features

* carry runtime implementation metadata ([#102](https://github.com/yschimke/compose-preview-contracts/issues/102)) ([d30def5](https://github.com/yschimke/compose-preview-contracts/commit/d30def52060190c35200db799453da9eb5ba2c77))

## [3.7.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.6.0...v3.7.0) (2026-09-22)


### Features

* declare catalog Compose source adapters ([#101](https://github.com/yschimke/compose-preview-contracts/issues/101)) ([895a87b](https://github.com/yschimke/compose-preview-contracts/commit/895a87b038bb4921f229f1a63ff776ad8d68dbeb))


### Bug Fixes

* **release:** skip empty Maven publications ([#98](https://github.com/yschimke/compose-preview-contracts/issues/98)) ([ad6d7b5](https://github.com/yschimke/compose-preview-contracts/commit/ad6d7b536a94b083ca8356e034338df4364197ce))

## [3.6.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.5.0...v3.6.0) (2026-09-20)


### Features

* **ui-builder:** add renderer surface protocol v2 ([#97](https://github.com/yschimke/compose-preview-contracts/issues/97)) ([5d2fe8e](https://github.com/yschimke/compose-preview-contracts/commit/5d2fe8eff9357d2abffa8a58feb9e8c2f73fcf5d))

## [3.5.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.4.0...v3.5.0) (2026-09-20)


### Features

* **ui-builder:** declare browser preview renderers ([#94](https://github.com/yschimke/compose-preview-contracts/issues/94)) ([4cfb67b](https://github.com/yschimke/compose-preview-contracts/commit/4cfb67b7e7263ae3ad976d1bacf8c4b5eae5677b))


### Bug Fixes

* **deps:** update dependency com.android.tools.build:gradle to v9.4.1 ([#92](https://github.com/yschimke/compose-preview-contracts/issues/92)) ([12f60d1](https://github.com/yschimke/compose-preview-contracts/commit/12f60d16a8076c4f22da42f43d778c1e8366a6bc))

## [3.4.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.3.0...v3.4.0) (2026-09-20)


### Features

* define catalog renderer runtime contracts ([#89](https://github.com/yschimke/compose-preview-contracts/issues/89)) ([56b1e14](https://github.com/yschimke/compose-preview-contracts/commit/56b1e1427e79296c7ea4ecd132600e97cd36eee0))

## [3.3.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.2.0...v3.3.0) (2026-09-19)


### Features

* carry a catalog's canvas adapter on the wasm capability ([#87](https://github.com/yschimke/compose-preview-contracts/issues/87)) ([32ec66f](https://github.com/yschimke/compose-preview-contracts/commit/32ec66feb6cac8d5715444a41ceee47f7d5940a4))

## [3.2.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.1.1...v3.2.0) (2026-09-19)


### Features

* carry a catalog's unrolled mock, and put the wasm capability behind a builder ([#84](https://github.com/yschimke/compose-preview-contracts/issues/84)) ([3f238e5](https://github.com/yschimke/compose-preview-contracts/commit/3f238e598aab989116389b1c65198c2bab6f5e32))
* put the catalog capability types behind builders ([#86](https://github.com/yschimke/compose-preview-contracts/issues/86)) ([d5add3c](https://github.com/yschimke/compose-preview-contracts/commit/d5add3ce7a658d3725bfc8e2aef508f867d41b5d))

## [3.1.1](https://github.com/yschimke/compose-preview-contracts/compare/v3.1.0...v3.1.1) (2026-09-17)


### Bug Fixes

* emit a flattened painter fill as SVG instead of an opaque raster ([#82](https://github.com/yschimke/compose-preview-contracts/issues/82)) ([bb339c4](https://github.com/yschimke/compose-preview-contracts/commit/bb339c4ee6bab281b9f84a9d42bb9b4b3a2274fb))

## [3.1.0](https://github.com/yschimke/compose-preview-contracts/compare/v3.0.0...v3.1.0) (2026-09-17)


### Features

* **build:** publish a BOM for every contract this repository ships ([#78](https://github.com/yschimke/compose-preview-contracts/issues/78)) ([b55647f](https://github.com/yschimke/compose-preview-contracts/commit/b55647f8fdcecbd65eec5c4ac96349deb5256175))
* **build:** publish only the modules a release changes ([#80](https://github.com/yschimke/compose-preview-contracts/issues/80)) ([0fe7fb2](https://github.com/yschimke/compose-preview-contracts/commit/0fe7fb27306059a9f0ee7c0cd636a8e50f8b2d76))


### Bug Fixes

* **build:** read the publish baseline from Maven Central, not from git ([#81](https://github.com/yschimke/compose-preview-contracts/issues/81)) ([1b4108d](https://github.com/yschimke/compose-preview-contracts/commit/1b4108dc585c2b9e8f8c1db9fca4cb23284bf5a6))

## [3.0.0](https://github.com/yschimke/compose-preview-contracts/compare/v2.20.0...v3.0.0) (2026-09-16)


### ⚠ BREAKING CHANGES

* put the cross-repo protocol types behind builders ([#76](https://github.com/yschimke/compose-preview-contracts/issues/76))

### Features

* put the cross-repo protocol types behind builders ([#76](https://github.com/yschimke/compose-preview-contracts/issues/76)) ([d73f639](https://github.com/yschimke/compose-preview-contracts/commit/d73f639df46566aa38ac0ad2d9267d09e2b379ab))

## [2.20.0](https://github.com/yschimke/compose-preview-contracts/compare/v2.19.0...v2.20.0) (2026-09-15)


### Features

* name the captured variable-font axes on exported SVG text ([#74](https://github.com/yschimke/compose-preview-contracts/issues/74)) ([dfcf6bf](https://github.com/yschimke/compose-preview-contracts/commit/dfcf6bf14df1a0272c62f19ec93cf5c199bacf2e)), closes [#71](https://github.com/yschimke/compose-preview-contracts/issues/71)

## [2.19.0](https://github.com/yschimke/compose-preview-contracts/compare/v2.18.0...v2.19.0) (2026-09-15)


### ⚠ BREAKING CHANGES

* carry variable-font axes per text run, not per face ([#70](https://github.com/yschimke/compose-preview-contracts/issues/70))

### Features

* carry variable-font axes per text run, not per face ([#70](https://github.com/yschimke/compose-preview-contracts/issues/70)) ([35ef9e8](https://github.com/yschimke/compose-preview-contracts/commit/35ef9e83e068c7f78caa9869e88055c03b66f5b6)), closes [#71](https://github.com/yschimke/compose-preview-contracts/issues/71)


### Bug Fixes

* **deps:** update kotlin to v2.4.20 ([#68](https://github.com/yschimke/compose-preview-contracts/issues/68)) ([a219704](https://github.com/yschimke/compose-preview-contracts/commit/a21970482797f7c5935826801e7502ceb9c01dd7))

## [2.18.0](https://github.com/yschimke/compose-preview-contracts/compare/v2.17.0...v2.18.0) (2026-09-11)


### Features

* extract screen document contracts from source generators ([#65](https://github.com/yschimke/compose-preview-contracts/issues/65)) ([18f8f0e](https://github.com/yschimke/compose-preview-contracts/commit/18f8f0e20f20fc29fd8f948a4a336b635ce4594a))

## [2.17.0](https://github.com/yschimke/compose-preview-contracts/compare/v2.16.0...v2.17.0) (2026-09-11)


### Features

* **ui-builder-protocol:** declare JSON and Remote document exports ([#63](https://github.com/yschimke/compose-preview-contracts/issues/63)) ([bac9248](https://github.com/yschimke/compose-preview-contracts/commit/bac9248795cb2b08d876f5ebb45b0c4afc2b2063))

## [2.16.0](https://github.com/yschimke/compose-preview-contracts/compare/v2.15.0...v2.16.0) (2026-09-10)


### Features

* **ui-builder:** let a design already open gain a component ([#61](https://github.com/yschimke/compose-preview-contracts/issues/61)) ([905e01d](https://github.com/yschimke/compose-preview-contracts/commit/905e01d44452f9f13d930bcfd3723183e68680db))

## [2.15.0](https://github.com/yschimke/compose-preview-contracts/compare/v2.14.0...v2.15.0) (2026-09-10)


### Features

* **ui-builder:** record where an imported component's body came from ([#59](https://github.com/yschimke/compose-preview-contracts/issues/59)) ([3acc5da](https://github.com/yschimke/compose-preview-contracts/commit/3acc5da6ba4370459082266c9d684f9d7553d1c8))

## [2.14.0](https://github.com/yschimke/compose-preview-contracts/compare/v2.13.0...v2.14.0) (2026-09-09)


### Features

* **ui-builder:** carry a design's own components, and one reader for the dictionary in scope ([#57](https://github.com/yschimke/compose-preview-contracts/issues/57)) ([a236e3f](https://github.com/yschimke/compose-preview-contracts/commit/a236e3f355bb1b359ea32eb934cf476f021beec6))

## [2.13.0](https://github.com/yschimke/compose-preview-contracts/compare/v2.12.0...v2.13.0) (2026-09-09)


### Features

* **ui-builder:** publish the comment webhook event shape ([#55](https://github.com/yschimke/compose-preview-contracts/issues/55)) ([7fa9500](https://github.com/yschimke/compose-preview-contracts/commit/7fa95005f857af86657d9e35c9124400cdf4ac70))

## [2.12.0](https://github.com/yschimke/compose-preview-contracts/compare/v2.11.0...v2.12.0) (2026-09-09)


### Features

* **ui-builder:** publish the design sidecar wire shapes ([#53](https://github.com/yschimke/compose-preview-contracts/issues/53)) ([2bbe8aa](https://github.com/yschimke/compose-preview-contracts/commit/2bbe8aa63af706900df432c045b9299f6590d3ce))

## [2.11.0](https://github.com/yschimke/compose-preview-contracts/compare/v2.10.0...v2.11.0) (2026-09-07)


### Features

* **ui-builder-protocol:** add the bundle export format ([#51](https://github.com/yschimke/compose-preview-contracts/issues/51)) ([0de35e3](https://github.com/yschimke/compose-preview-contracts/commit/0de35e30f66a097c50f1296849a0ad950ed656bb))

## [2.10.0](https://github.com/yschimke/compose-preview-contracts/compare/v2.9.0...v2.10.0) (2026-09-06)


### Features

* **ui-builder-protocol:** RemoveNodePropertyMutationV1, the explicit spelling of an unset ([#50](https://github.com/yschimke/compose-preview-contracts/issues/50)) ([f158864](https://github.com/yschimke/compose-preview-contracts/commit/f1588649ed7ff39b6002fa708a1e7f437addaff1))


### Bug Fixes

* **deps:** update dependency com.squareup.okio:okio to v3.18.2 ([#48](https://github.com/yschimke/compose-preview-contracts/issues/48)) ([92e8802](https://github.com/yschimke/compose-preview-contracts/commit/92e8802a743a4107107441f70d80b797e4dea899))

## [2.9.0](https://github.com/yschimke/compose-preview-contracts/compare/v2.8.0...v2.9.0) (2026-09-06)


### Features

* **ui-builder-protocol:** let a design name the devices it exports as ([#46](https://github.com/yschimke/compose-preview-contracts/issues/46)) ([f3a3ad1](https://github.com/yschimke/compose-preview-contracts/commit/f3a3ad1b1ea494a2639409cf083ac7c92f70ae94))

## [2.8.0](https://github.com/yschimke/compose-preview-contracts/compare/v2.7.0...v2.8.0) (2026-09-05)


### Features

* **ui-builder-protocol:** the layout vocabulary a design can actually be built with ([#44](https://github.com/yschimke/compose-preview-contracts/issues/44)) ([53cb065](https://github.com/yschimke/compose-preview-contracts/commit/53cb065331ab51e50d0526bf156087828eff8dd1))

## [2.7.0](https://github.com/yschimke/compose-preview-contracts/compare/v2.6.0...v2.7.0) (2026-09-05)


### Features

* **ui-builder-protocol:** carry a theme typeface on the design environment ([#42](https://github.com/yschimke/compose-preview-contracts/issues/42)) ([d47fc38](https://github.com/yschimke/compose-preview-contracts/commit/d47fc381b6b2a15b250f5188db9f62792c0e8080))

## [2.6.0](https://github.com/yschimke/compose-preview-contracts/compare/v2.5.0...v2.6.0) (2026-09-04)


### Features

* **ui-builder-protocol:** mutations for the v1 document fields nothing could author ([#40](https://github.com/yschimke/compose-preview-contracts/issues/40)) ([ace921c](https://github.com/yschimke/compose-preview-contracts/commit/ace921cd7066d9dc723b956e7e4fbf64142342bf))

## [2.5.0](https://github.com/yschimke/compose-preview-contracts/compare/v2.4.0...v2.5.0) (2026-09-02)


### Features

* carry the curved-text font family into the figma-svg export ([#38](https://github.com/yschimke/compose-preview-contracts/issues/38)) ([31cac04](https://github.com/yschimke/compose-preview-contracts/commit/31cac046de9a9eceb14d5636f5e9e5d544a12f0a))

## [2.4.0](https://github.com/yschimke/compose-preview-contracts/compare/v2.3.0...v2.4.0) (2026-09-02)


### Features

* publish parity issues protocol ([#34](https://github.com/yschimke/compose-preview-contracts/issues/34)) ([253f26b](https://github.com/yschimke/compose-preview-contracts/commit/253f26baf55e3f7339193579893a8788fbd6ce22))


### Bug Fixes

* **deps:** update dependency com.android.tools.build:gradle to v9.4.0 ([#36](https://github.com/yschimke/compose-preview-contracts/issues/36)) ([fca552e](https://github.com/yschimke/compose-preview-contracts/commit/fca552efa30155e47fbf29d7747cd7c232cdf0a3))
* regenerate parity protocol ABI ([#37](https://github.com/yschimke/compose-preview-contracts/issues/37)) ([4044653](https://github.com/yschimke/compose-preview-contracts/commit/40446533ff3398e1ff98cf750310ae583541612d))

## [2.3.0](https://github.com/yschimke/compose-preview-contracts/compare/v2.2.0...v2.3.0) (2026-09-01)


### Features

* **ui-builder:** add catalog upgrade protocol ([#32](https://github.com/yschimke/compose-preview-contracts/issues/32)) ([c58f4c1](https://github.com/yschimke/compose-preview-contracts/commit/c58f4c1295c3377fac3ea8ce795dbdd54c1ee08d))
* **ui-builder:** add typed environment mutations ([#30](https://github.com/yschimke/compose-preview-contracts/issues/30)) ([0d9575f](https://github.com/yschimke/compose-preview-contracts/commit/0d9575f5ab6f826fa52212093272e16f5a964a23))
* **ui-builder:** expose committed document timestamp ([#31](https://github.com/yschimke/compose-preview-contracts/issues/31)) ([2087329](https://github.com/yschimke/compose-preview-contracts/commit/2087329ac780987a95ed3ee3e732bc285d69b50a))

## [2.2.0](https://github.com/yschimke/compose-preview-contracts/compare/v2.1.0...v2.2.0) (2026-08-31)


### Features

* add UI builder protocol ([#27](https://github.com/yschimke/compose-preview-contracts/issues/27)) ([1206d09](https://github.com/yschimke/compose-preview-contracts/commit/1206d0901988c66e803556b03eb688a6d6af1f40))

## [2.1.0](https://github.com/yschimke/compose-preview-contracts/compare/v2.0.0...v2.1.0) (2026-08-29)


### ⚠ BREAKING CHANGES

* declare the wire shapes in the protocol, not around it ([#23](https://github.com/yschimke/compose-preview-contracts/issues/23))

### Features

* declare the wire shapes in the protocol, not around it ([#23](https://github.com/yschimke/compose-preview-contracts/issues/23)) ([78efe27](https://github.com/yschimke/compose-preview-contracts/commit/78efe27e768248c1046e140bc59768ba09048e97))

## [2.0.0](https://github.com/yschimke/compose-preview-contracts/compare/v1.46.2...v2.0.0) (2026-08-29)


### ⚠ BREAKING CHANGES

* take ownership of the published contract coordinates

### Features

* stand the wire contracts up as their own repository ([611bd2b](https://github.com/yschimke/compose-preview-contracts/commit/611bd2b087cd718b2a2a9da4b56e6409c32e2640))
* take ownership of the published contract coordinates ([6581417](https://github.com/yschimke/compose-preview-contracts/commit/658141706c97742b95ddf98e1e92880fef446904))


### Bug Fixes

* **ci:** one Renovate config, on the shared preset ([a70e7d1](https://github.com/yschimke/compose-preview-contracts/commit/a70e7d1d7f37970bac12dac182d6ed218a41b5a2))
* **ci:** one Renovate config, on the shared preset ([5f7b0f8](https://github.com/yschimke/compose-preview-contracts/commit/5f7b0f8ba07e74f8e8b1e1cc215b4ceaeb155bf1))
* **deps:** prune the version catalog to what this repo builds ([5102c58](https://github.com/yschimke/compose-preview-contracts/commit/5102c580347f9b09ec343391972a347b082d6dac))
* **deps:** prune the version catalog to what this repo builds ([ac1c477](https://github.com/yschimke/compose-preview-contracts/commit/ac1c47779c909aca8d6119261c61da48cf606bbe))
* refuse to publish coordinates compose-ai-tools still owns ([0678bcf](https://github.com/yschimke/compose-preview-contracts/commit/0678bcfe45b548058adba07427f4c8c67e1c485a))
* **release:** move last-release-sha to the root, where it is read ([#21](https://github.com/yschimke/compose-preview-contracts/issues/21)) ([22338b9](https://github.com/yschimke/compose-preview-contracts/commit/22338b938ee978563374fa7db2a5d8b36da684a0))
* **release:** seed the manifest at the last released version ([0c9fedd](https://github.com/yschimke/compose-preview-contracts/commit/0c9fedde5c63163312ada791ae65313d2ab54ee4))
* **release:** seed the manifest at the last released version ([8380576](https://github.com/yschimke/compose-preview-contracts/commit/83805768905757fde77a6098d0111ebb3f8825a2))
