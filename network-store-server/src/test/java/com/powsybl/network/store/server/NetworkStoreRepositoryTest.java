/**
 * Copyright (c) 2022, RTE (http://www.rte-france.com)
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 */
package com.powsybl.network.store.server;

import com.powsybl.iidm.network.regulation.RegulationMode;
import com.powsybl.network.store.model.*;
import com.powsybl.network.store.model.svattributes.*;
import com.powsybl.network.store.server.dto.OwnerInfo;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author Etienne Lesot <etienne.lesot at rte-france.com>
 */
@SpringBootTest
class NetworkStoreRepositoryTest {

    private static final UUID NETWORK_UUID = UUID.fromString("7928181c-7977-4592-ba19-88027e4254e4");

    @Autowired
    private NetworkStoreRepository networkStoreRepository;

    @AfterEach
    void tearDown() {
        networkStoreRepository.deleteNetwork(NETWORK_UUID);
    }

    @Test
    void insertTemporaryLimitsInLinesTest() {

        String equipmentIdA = "idLineA";
        String equipmentIdB = "idLineB";

        OwnerInfo infoLineA = new OwnerInfo(
                equipmentIdA,
                ResourceType.LINE,
                NETWORK_UUID,
                Resource.INITIAL_VARIANT_NUM
        );
        OwnerInfo infoLineB = new OwnerInfo(
                equipmentIdB,
                ResourceType.LINE,
                NETWORK_UUID,
                Resource.INITIAL_VARIANT_NUM
        );
        OwnerInfo infoLineX = new OwnerInfo(
                "badID",
                ResourceType.LINE,
                NETWORK_UUID,
                Resource.INITIAL_VARIANT_NUM
        );

        Resource<LineAttributes> resLineA = Resource.lineBuilder()
                .id(equipmentIdA)
                .attributes(LineAttributes.builder()
                        .voltageLevelId1("vl1")
                        .voltageLevelId2("vl2")
                        .name("idLineA")
                        .operationalLimitsGroups1(new HashMap<>(Map.of("group1", OperationalLimitsGroupAttributes.builder()
                                .id("group1")
                                .currentLimits(LimitsAttributes.builder().permanentLimit(20.).build())
                                .properties(Map.of("prop1", "value1", "prop2", "value2"))
                                .build())))
                        .build())
                .build();

        Resource<LineAttributes> resLineB = Resource.lineBuilder()
                .id(equipmentIdB)
                .attributes(LineAttributes.builder()
                        .voltageLevelId1("vl1")
                        .voltageLevelId2("vl2")
                        .name("idLineB")
                        .operationalLimitsGroups1(new HashMap<>(Map.of("group1", OperationalLimitsGroupAttributes.builder()
                                .id("group1")
                                .currentLimits(LimitsAttributes.builder().permanentLimit(20.).build())
                                .properties(Map.of("prop1", "value1", "prop2", "value2"))
                            .build())))
                        .build())
                .build();

        assertEquals(resLineA.getId(), infoLineA.getEquipmentId());
        assertEquals(resLineB.getId(), infoLineB.getEquipmentId());
        assertNotEquals(resLineA.getId(), infoLineX.getEquipmentId());

        List<Resource<LineAttributes>> lines = new ArrayList<>();
        lines.add(resLineA);
        lines.add(resLineB);

        TreeMap<Integer, TemporaryLimitAttributes> temporaryLimitsA1 = new TreeMap<>();
        temporaryLimitsA1.put(100, TemporaryLimitAttributes.builder()
                .acceptableDuration(100)
                .build());

        TreeMap<Integer, TemporaryLimitAttributes> temporaryLimitsA2 = new TreeMap<>();
        temporaryLimitsA2.put(100, TemporaryLimitAttributes.builder()
                .acceptableDuration(100)
                .build());
        temporaryLimitsA2.put(200, TemporaryLimitAttributes.builder()
                .acceptableDuration(200)
                .build());

        TreeMap<Integer, TemporaryLimitAttributes> temporaryLimitsB1 = new TreeMap<>();
        temporaryLimitsB1.put(100, TemporaryLimitAttributes.builder()
                .acceptableDuration(100)
                .build());
        temporaryLimitsB1.put(200, TemporaryLimitAttributes.builder()
                .acceptableDuration(200)
                .build());
        temporaryLimitsB1.put(300, TemporaryLimitAttributes.builder()
                .acceptableDuration(300)
                .build());

        TreeMap<Integer, TemporaryLimitAttributes> temporaryLimitsX1 = new TreeMap<>();
        temporaryLimitsX1.put(100, TemporaryLimitAttributes.builder()
                .acceptableDuration(100)
                .build());

        Map<OwnerInfo, Map<Integer, Map<String, OperationalLimitsGroupAttributes>>> map = new HashMap<>();
        OperationalLimitsGroupAttributes operationalLimitsGroupAttributesA1 = new OperationalLimitsGroupAttributes();
        LimitsAttributes.builder().temporaryLimits(temporaryLimitsA1).build();
        operationalLimitsGroupAttributesA1.setCurrentLimits(LimitsAttributes.builder().temporaryLimits(temporaryLimitsA1).build());
        operationalLimitsGroupAttributesA1.setProperties(Map.of("prop1", "value1", "prop2", "value2"));
        OperationalLimitsGroupAttributes operationalLimitsGroupAttributesA2 = new OperationalLimitsGroupAttributes();
        operationalLimitsGroupAttributesA2.setCurrentLimits(LimitsAttributes.builder().temporaryLimits(temporaryLimitsA2).build());
        operationalLimitsGroupAttributesA2.setProperties(Map.of("prop1", "value1", "prop2", "value2"));
        map.put(infoLineA, Map.of(
                        1, Map.of("group1", operationalLimitsGroupAttributesA1),
                        2, Map.of("group1", operationalLimitsGroupAttributesA2)
                )
        );

        OperationalLimitsGroupAttributes operationalLimitsGroupAttributesB1 = new OperationalLimitsGroupAttributes();
        operationalLimitsGroupAttributesB1.setCurrentLimits(LimitsAttributes.builder().temporaryLimits(temporaryLimitsB1).build());
        operationalLimitsGroupAttributesB1.setProperties(Map.of("prop1", "value1", "prop2", "value2"));
        map.put(infoLineB, Map.of(
                        1, Map.of("group1", operationalLimitsGroupAttributesB1)
                )
        );
        OperationalLimitsGroupAttributes operationalLimitsGroupAttributesX1 = new OperationalLimitsGroupAttributes();
        operationalLimitsGroupAttributesX1.setCurrentLimits(LimitsAttributes.builder().temporaryLimits(temporaryLimitsX1).build());
        map.put(infoLineX, Map.of(
                        1, Map.of("group1", operationalLimitsGroupAttributesX1)
                )
        );

        assertNull(resLineA.getAttributes().getOperationalLimitsGroup1("group1").getCurrentLimits().getTemporaryLimits());
        assertNull(resLineA.getAttributes().getOperationalLimitsGroup2("group1"));
        assertNull(resLineB.getAttributes().getOperationalLimitsGroup1("group1").getCurrentLimits().getTemporaryLimits());
        assertNull(resLineB.getAttributes().getOperationalLimitsGroup2("group1"));

        networkStoreRepository.getLimitsHandler().insertOperationalLimitsGroupsInEquipments(NETWORK_UUID, lines, new HashMap<>());

        assertNull(resLineA.getAttributes().getOperationalLimitsGroup1("group1").getCurrentLimits().getTemporaryLimits());
        assertNull(resLineA.getAttributes().getOperationalLimitsGroup2("group1"));
        assertNull(resLineB.getAttributes().getOperationalLimitsGroup1("group1").getCurrentLimits().getTemporaryLimits());
        assertNull(resLineB.getAttributes().getOperationalLimitsGroup2("group1"));

        networkStoreRepository.getLimitsHandler().insertOperationalLimitsGroupsInEquipments(NETWORK_UUID, lines, map);
        assertNotNull(resLineA.getAttributes().getOperationalLimitsGroup1("group1").getCurrentLimits().getTemporaryLimits());
        assertNotNull(resLineA.getAttributes().getOperationalLimitsGroup2("group1").getCurrentLimits().getTemporaryLimits());
        assertNotNull(resLineA.getAttributes().getOperationalLimitsGroup1("group1").getProperties());
        assertEquals(1, resLineA.getAttributes().getOperationalLimitsGroup1("group1").getCurrentLimits().getTemporaryLimits().size());
        assertEquals(2, resLineA.getAttributes().getOperationalLimitsGroup2("group1").getCurrentLimits().getTemporaryLimits().size());
        assertEquals(2, resLineA.getAttributes().getOperationalLimitsGroup1("group1").getProperties().size());
        assertEquals(Map.of("prop1", "value1", "prop2", "value2"), resLineA.getAttributes().getOperationalLimitsGroup1("group1").getProperties());
        assertNotNull(resLineB.getAttributes().getOperationalLimitsGroup1("group1").getCurrentLimits().getTemporaryLimits());
        assertNull(resLineB.getAttributes().getOperationalLimitsGroup2("group1"));
        assertEquals(3, resLineB.getAttributes().getOperationalLimitsGroup1("group1").getCurrentLimits().getTemporaryLimits().size());
        assertEquals(2, resLineB.getAttributes().getOperationalLimitsGroup1("group1").getProperties().size());
    }

    @Test
    void insertReactiveCapabilityCurvesInGeneratorsTest() {

        String equipmentIdA = "idGeneratorA";
        String equipmentIdB = "idGeneratorB";
        String equipmentIdMinMax = "idGeneratorMinMax";

        OwnerInfo infoGeneratorA = new OwnerInfo(
                equipmentIdA,
                ResourceType.GENERATOR,
                NETWORK_UUID,
                Resource.INITIAL_VARIANT_NUM
        );
        OwnerInfo infoGeneratorB = new OwnerInfo(
                equipmentIdB,
                ResourceType.GENERATOR,
                NETWORK_UUID,
                Resource.INITIAL_VARIANT_NUM
        );
        OwnerInfo infoGeneratorMinMax = new OwnerInfo(
                equipmentIdMinMax,
                ResourceType.GENERATOR,
                NETWORK_UUID,
                Resource.INITIAL_VARIANT_NUM
        );
        OwnerInfo infoGeneratorX = new OwnerInfo(
                "badID",
                ResourceType.GENERATOR,
                NETWORK_UUID,
                Resource.INITIAL_VARIANT_NUM
        );

        Resource<GeneratorAttributes> resGeneratorA = Resource.generatorBuilder()
                .id(equipmentIdA)
                .attributes(GeneratorAttributes.builder()
                        .voltageLevelId("vl1")
                        .name("idGeneratorA")
                        .build()) // In this case, the reactivelimits are not initialized
                .build();

        Resource<GeneratorAttributes> resGeneratorB = Resource.generatorBuilder()
                .id(equipmentIdB)
                .attributes(GeneratorAttributes.builder()
                        .voltageLevelId("vl2")
                        .name("idGeneratorB")
                        .reactiveLimits(ReactiveCapabilityCurveAttributes.builder().build()) // In this case, the reactivelimits are already initialized as ReactiveCapabilityCurveAttributes
                        .build())
                .build();

        Resource<GeneratorAttributes> resGeneratorMinMax = Resource.generatorBuilder()
                .id(equipmentIdMinMax)
                .attributes(GeneratorAttributes.builder()
                        .voltageLevelId("vl3")
                        .name("idGeneratorMinMax")
                        .reactiveLimits(MinMaxReactiveLimitsAttributes.builder() // In this case, the reactivelimits are already initialized as MinMaxReactiveLimitsAttributes
                                .maxQ(50.)
                                .minQ(20.)
                                .build())
                        .build())
                .build();

        assertEquals(resGeneratorA.getId(), infoGeneratorA.getEquipmentId());
        assertEquals(resGeneratorB.getId(), infoGeneratorB.getEquipmentId());
        assertEquals(resGeneratorMinMax.getId(), infoGeneratorMinMax.getEquipmentId());
        assertNotEquals(resGeneratorA.getId(), infoGeneratorX.getEquipmentId());
        assertNotEquals(resGeneratorB.getId(), infoGeneratorX.getEquipmentId());
        assertNotEquals(resGeneratorMinMax.getId(), infoGeneratorX.getEquipmentId());

        ReactiveCapabilityCurvePointAttributes curvePointOka = ReactiveCapabilityCurvePointAttributes.builder()
                .minQ(-100.)
                .maxQ(100.)
                .p(0.)
                .build();

        ReactiveCapabilityCurvePointAttributes curvePointOkb = ReactiveCapabilityCurvePointAttributes.builder()
                .minQ(10.)
                .maxQ(30.)
                .p(20.)
                .build();

        ReactiveCapabilityCurvePointAttributes curvePointOkc = ReactiveCapabilityCurvePointAttributes.builder()
                .minQ(5.)
                .maxQ(25.)
                .p(15.)
                .build();

        // If there are multiple instance of a curve point with the same value P, only one is kept.
        ReactiveCapabilityCurvePointAttributes curvePointSameValueP = ReactiveCapabilityCurvePointAttributes.builder()
                .minQ(10.)
                .maxQ(30.)
                .p(20.)
                .build();

        ReactiveCapabilityCurvePointAttributes curvePointWrongEquipmentId = ReactiveCapabilityCurvePointAttributes.builder()
                .minQ(10.)
                .maxQ(30.)
                .p(20.)
                .build();

        List<Resource<GeneratorAttributes>> generators = new ArrayList<>();
        generators.add(resGeneratorA);
        generators.add(resGeneratorB);
        generators.add(resGeneratorMinMax);

        List<ReactiveCapabilityCurvePointAttributes> curvePointsForGeneratorA = new ArrayList<>();
        curvePointsForGeneratorA.add(curvePointOka);
        curvePointsForGeneratorA.add(curvePointOkb);
        curvePointsForGeneratorA.add(curvePointOkc);
        curvePointsForGeneratorA.add(curvePointSameValueP);

        List<ReactiveCapabilityCurvePointAttributes> curvePointsForGeneratorB = new ArrayList<>();
        curvePointsForGeneratorB.add(curvePointOka);
        curvePointsForGeneratorB.add(curvePointOkb);

        List<ReactiveCapabilityCurvePointAttributes> curvePointsX = new ArrayList<>();
        curvePointsX.add(curvePointWrongEquipmentId);

        Map<OwnerInfo, List<ReactiveCapabilityCurvePointAttributes>> map = new HashMap<>();

        map.put(infoGeneratorA, curvePointsForGeneratorA);
        map.put(infoGeneratorB, curvePointsForGeneratorB);
        map.put(infoGeneratorX, curvePointsX);

        assertNull(resGeneratorA.getAttributes().getReactiveLimits());
        assertInstanceOf(ReactiveCapabilityCurveAttributes.class, resGeneratorB.getAttributes().getReactiveLimits());
        assertNull(((ReactiveCapabilityCurveAttributes) resGeneratorB.getAttributes().getReactiveLimits()).getPoints());
        assertInstanceOf(MinMaxReactiveLimitsAttributes.class, resGeneratorMinMax.getAttributes().getReactiveLimits());

        networkStoreRepository.insertReactiveCapabilityCurvePointsInEquipments(NETWORK_UUID, generators, new HashMap<>());

        assertNull(resGeneratorA.getAttributes().getReactiveLimits());
        assertInstanceOf(ReactiveCapabilityCurveAttributes.class, resGeneratorB.getAttributes().getReactiveLimits());
        assertNull(((ReactiveCapabilityCurveAttributes) resGeneratorB.getAttributes().getReactiveLimits()).getPoints());
        assertInstanceOf(MinMaxReactiveLimitsAttributes.class, resGeneratorMinMax.getAttributes().getReactiveLimits());

        networkStoreRepository.insertReactiveCapabilityCurvePointsInEquipments(NETWORK_UUID, generators, map);

        assertInstanceOf(ReactiveCapabilityCurveAttributes.class, resGeneratorA.getAttributes().getReactiveLimits());
        assertNotNull(((ReactiveCapabilityCurveAttributes) resGeneratorA.getAttributes().getReactiveLimits()).getPoints());
        assertEquals(3, ((ReactiveCapabilityCurveAttributes) resGeneratorA.getAttributes().getReactiveLimits()).getPoints().size());

        assertInstanceOf(ReactiveCapabilityCurveAttributes.class, resGeneratorB.getAttributes().getReactiveLimits());
        assertNotNull(((ReactiveCapabilityCurveAttributes) resGeneratorB.getAttributes().getReactiveLimits()).getPoints());
        assertEquals(2, ((ReactiveCapabilityCurveAttributes) resGeneratorB.getAttributes().getReactiveLimits()).getPoints().size());

        assertInstanceOf(MinMaxReactiveLimitsAttributes.class, resGeneratorMinMax.getAttributes().getReactiveLimits());
    }

    @Test
    void insertTapChangerStepsInTwoWindingsTranformerTest() {

        String equipmentIdA = "id2WTransformerA";
        String equipmentIdB = "id2WTransformerB";

        OwnerInfo info2WTransformerA = new OwnerInfo(
                equipmentIdA,
                ResourceType.TWO_WINDINGS_TRANSFORMER,
                NETWORK_UUID,
                Resource.INITIAL_VARIANT_NUM
        );
        OwnerInfo info2WTransformerB = new OwnerInfo(
                equipmentIdB,
                ResourceType.TWO_WINDINGS_TRANSFORMER,
                NETWORK_UUID,
                Resource.INITIAL_VARIANT_NUM
        );
        OwnerInfo info2WTransformerX = new OwnerInfo(
                "badID",
                ResourceType.TWO_WINDINGS_TRANSFORMER,
                NETWORK_UUID,
                Resource.INITIAL_VARIANT_NUM
        );

        Resource<TwoWindingsTransformerAttributes> res2WTransformerA = Resource.twoWindingsTransformerBuilder()
                .id(equipmentIdA)
                .attributes(TwoWindingsTransformerAttributes.builder()
                        .voltageLevelId1("vl1")
                        .voltageLevelId2("vl2")
                        .name("id2WTransformerA")
                        .ratioTapChangerAttributes(RatioTapChangerAttributes.builder()
                                .lowTapPosition(20)
                                .build())
                        .build())
                .build();

        Resource<TwoWindingsTransformerAttributes> res2WTransformerB = Resource.twoWindingsTransformerBuilder()
                .id(equipmentIdB)
                .attributes(TwoWindingsTransformerAttributes.builder()
                        .voltageLevelId1("vl1")
                        .voltageLevelId2("vl2")
                        .name("id2WTransformerB")
                        .phaseTapChangerAttributes(PhaseTapChangerAttributes.builder()
                                .lowTapPosition(30)
                                .build())
                        .build())
                .build();

        assertEquals(res2WTransformerA.getId(), info2WTransformerA.getEquipmentId());
        assertEquals(res2WTransformerB.getId(), info2WTransformerB.getEquipmentId());
        assertNotEquals(res2WTransformerA.getId(), info2WTransformerX.getEquipmentId());

        TapChangerStepAttributes ratioStepA1 = TapChangerStepAttributes.builder()
                .rho(1.)
                .r(1.)
                .g(1.)
                .b(1.)
                .x(1.)
                .side(0)
                .index(0)
                .type(TapChangerType.RATIO)
                .build();

        TapChangerStepAttributes ratioStepA2 = TapChangerStepAttributes.builder()
                .rho(2.)
                .r(2.)
                .g(2.)
                .b(2.)
                .x(2.)
                .side(0)
                .index(1)
                .type(TapChangerType.RATIO)
                .build();

        TapChangerStepAttributes ratioStepA3 = TapChangerStepAttributes.builder()
                .rho(3.)
                .r(3.)
                .g(3.)
                .b(3.)
                .x(3.)
                .side(0)
                .index(2)
                .type(TapChangerType.RATIO)
                .build();

        TapChangerStepAttributes phaseStepB1 = TapChangerStepAttributes.builder()
                .rho(10.)
                .r(10.)
                .g(10.)
                .b(10.)
                .x(10.)
                .alpha(10.)
                .side(0)
                .index(0)
                .type(TapChangerType.PHASE)
                .build();

        TapChangerStepAttributes phaseStepB2 = TapChangerStepAttributes.builder()
                .rho(20.)
                .r(20.)
                .g(20.)
                .b(20.)
                .x(20.)
                .alpha(20.)
                .side(0)
                .index(1)
                .type(TapChangerType.PHASE)
                .build();

        TapChangerStepAttributes phaseStepB3 = TapChangerStepAttributes.builder()
                .rho(30.)
                .r(30.)
                .g(30.)
                .b(30.)
                .x(30.)
                .alpha(30.)
                .side(0)
                .index(2)
                .type(TapChangerType.PHASE)
                .build();

        TapChangerStepAttributes phaseStepB4 = TapChangerStepAttributes.builder()
                .rho(40.)
                .r(40.)
                .g(40.)
                .b(40.)
                .x(40.)
                .alpha(40.)
                .side(0)
                .index(3)
                .type(TapChangerType.PHASE)
                .build();

        assertEquals(TapChangerType.RATIO, ratioStepA1.getType());
        assertEquals(TapChangerType.PHASE, phaseStepB1.getType());

        List<Resource<TwoWindingsTransformerAttributes>> twoWTransformers = new ArrayList<>();
        twoWTransformers.add(res2WTransformerA);
        twoWTransformers.add(res2WTransformerB);

        List<TapChangerStepAttributes> tapChangerStepsA = new ArrayList<>();
        tapChangerStepsA.add(ratioStepA1);
        tapChangerStepsA.add(ratioStepA2);
        tapChangerStepsA.add(ratioStepA3);

        List<TapChangerStepAttributes> tapChangerStepsB = new ArrayList<>();
        tapChangerStepsB.add(phaseStepB1);
        tapChangerStepsB.add(phaseStepB2);
        tapChangerStepsB.add(phaseStepB3);
        tapChangerStepsB.add(phaseStepB4);

        Map<OwnerInfo, List<TapChangerStepAttributes>> mapA = new HashMap<>();
        Map<OwnerInfo, List<TapChangerStepAttributes>> mapB = new HashMap<>();

        mapA.put(info2WTransformerA, tapChangerStepsA);
        mapB.put(info2WTransformerB, tapChangerStepsB);

        assertNull(res2WTransformerA.getAttributes().getRatioTapChangerAttributes().getSteps());
        assertNull(res2WTransformerA.getAttributes().getPhaseTapChangerAttributes());
        assertNull(res2WTransformerB.getAttributes().getRatioTapChangerAttributes());
        assertNull(res2WTransformerB.getAttributes().getPhaseTapChangerAttributes().getSteps());

        networkStoreRepository.insertTapChangerStepsInEquipments(NETWORK_UUID, twoWTransformers, new HashMap<>());

        assertNull(res2WTransformerA.getAttributes().getRatioTapChangerAttributes().getSteps());
        assertNull(res2WTransformerA.getAttributes().getPhaseTapChangerAttributes());
        assertNull(res2WTransformerB.getAttributes().getRatioTapChangerAttributes());
        assertNull(res2WTransformerB.getAttributes().getPhaseTapChangerAttributes().getSteps());

        networkStoreRepository.insertTapChangerStepsInEquipments(NETWORK_UUID, twoWTransformers, mapA);
        assertNotNull(res2WTransformerA.getAttributes().getRatioTapChangerAttributes().getSteps());
        assertNull(res2WTransformerA.getAttributes().getPhaseTapChangerAttributes());
        assertEquals(3, res2WTransformerA.getAttributes().getRatioTapChangerAttributes().getSteps().size());

        networkStoreRepository.insertTapChangerStepsInEquipments(NETWORK_UUID, twoWTransformers, mapB);
        assertNotNull(res2WTransformerB.getAttributes().getPhaseTapChangerAttributes().getSteps());
        assertNull(res2WTransformerB.getAttributes().getRatioTapChangerAttributes());
        assertEquals(4, res2WTransformerB.getAttributes().getPhaseTapChangerAttributes().getSteps().size());

    }

    @SuppressWarnings("checkstyle:MethodLength")
    @Test
    void insertTapChangerStepsInThreeWindingsTranformerTest() {

        String equipmentIdA = "id3WTransformerA";
        String equipmentIdB = "id3WTransformerB";

        OwnerInfo info3WTransformerA = new OwnerInfo(
                equipmentIdA,
                ResourceType.THREE_WINDINGS_TRANSFORMER,
                NETWORK_UUID,
                Resource.INITIAL_VARIANT_NUM
        );
        OwnerInfo info3WTransformerB = new OwnerInfo(
                equipmentIdB,
                ResourceType.THREE_WINDINGS_TRANSFORMER,
                NETWORK_UUID,
                Resource.INITIAL_VARIANT_NUM
        );
        OwnerInfo info3WTransformerX = new OwnerInfo(
                "badID",
                ResourceType.TWO_WINDINGS_TRANSFORMER,
                NETWORK_UUID,
                Resource.INITIAL_VARIANT_NUM
        );

        Resource<ThreeWindingsTransformerAttributes> res3WTransformerA = Resource.threeWindingsTransformerBuilder()
                .id(equipmentIdA)
                .attributes(ThreeWindingsTransformerAttributes.builder()
                        .name("id3WTransformerA")
                        .ratedU0(1)
                        .leg1(LegAttributes.builder()
                                .ratioTapChangerAttributes(RatioTapChangerAttributes.builder()
                                .lowTapPosition(20)
                                .build())
                        .build()
                        )
                        .leg2(new LegAttributes())
                        .leg3(new LegAttributes())
                        .build())
                .build();

        Resource<ThreeWindingsTransformerAttributes> res3WTransformerB = Resource.threeWindingsTransformerBuilder()
                .id(equipmentIdB)
                .attributes(ThreeWindingsTransformerAttributes.builder()
                        .name("id3WTransformerB")
                        .ratedU0(1)
                        .leg1(new LegAttributes())
                        .leg2(LegAttributes.builder()
                                .phaseTapChangerAttributes(PhaseTapChangerAttributes.builder()
                                .lowTapPosition(20)
                                .build())
                        .build()
                        )
                        .leg3(new LegAttributes())
                        .build())
                .build();

        assertEquals(res3WTransformerA.getId(), info3WTransformerA.getEquipmentId());
        assertEquals(res3WTransformerB.getId(), info3WTransformerB.getEquipmentId());
        assertNotEquals(res3WTransformerA.getId(), info3WTransformerX.getEquipmentId());

        TapChangerStepAttributes ratioStepAS11 = TapChangerStepAttributes.builder()
                .rho(1.)
                .r(1.)
                .g(1.)
                .b(1.)
                .x(1.)
                .side(1)
                .index(0)
                .type(TapChangerType.RATIO)
                .build();

        TapChangerStepAttributes ratioStepAS12 = TapChangerStepAttributes.builder()
                .rho(2.)
                .r(2.)
                .g(2.)
                .b(2.)
                .x(2.)
                .side(1)
                .index(1)
                .type(TapChangerType.RATIO)
                .build();

        TapChangerStepAttributes ratioStepAS21 = TapChangerStepAttributes.builder()
                .rho(1.)
                .r(1.)
                .g(1.)
                .b(1.)
                .x(1.)
                .side(2)
                .index(0)
                .type(TapChangerType.RATIO)
                .build();

        TapChangerStepAttributes ratioStepAS22 = TapChangerStepAttributes.builder()
                .rho(2.)
                .r(2.)
                .g(2.)
                .b(2.)
                .x(2.)
                .side(2)
                .index(1)
                .type(TapChangerType.RATIO)
                .build();

        TapChangerStepAttributes ratioStepABad = TapChangerStepAttributes.builder()
                .rho(3.)
                .r(3.)
                .g(3.)
                .b(3.)
                .x(3.)
                .side(4) // this side doesn't exists
                .index(2)
                .type(TapChangerType.RATIO)
                .build();

        TapChangerStepAttributes phaseStepBS21 = TapChangerStepAttributes.builder()
                .rho(10.)
                .r(10.)
                .g(10.)
                .b(10.)
                .x(10.)
                .alpha(10.)
                .side(2)
                .index(0)
                .type(TapChangerType.PHASE)
                .build();

        TapChangerStepAttributes phaseStepBS22 = TapChangerStepAttributes.builder()
                .rho(20.)
                .r(20.)
                .g(20.)
                .b(20.)
                .x(20.)
                .alpha(20.)
                .side(2)
                .index(1)
                .type(TapChangerType.PHASE)
                .build();

        TapChangerStepAttributes phaseStepBS31 = TapChangerStepAttributes.builder()
                .rho(30.)
                .r(30.)
                .g(30.)
                .b(30.)
                .x(30.)
                .alpha(30.)
                .side(3)
                .index(0)
                .type(TapChangerType.PHASE)
                .build();

        TapChangerStepAttributes phaseStepBBad = TapChangerStepAttributes.builder()
                .rho(40.)
                .r(40.)
                .g(40.)
                .b(40.)
                .x(40.)
                .alpha(40.)
                .side(4) // this side doesn't exists
                .index(0)
                .type(TapChangerType.PHASE)
                .build();

        List<Resource<ThreeWindingsTransformerAttributes>> threeWTransformers = new ArrayList<>();
        threeWTransformers.add(res3WTransformerA);
        threeWTransformers.add(res3WTransformerB);

        List<TapChangerStepAttributes> tapChangerStepsA = new ArrayList<>();
        tapChangerStepsA.add(ratioStepAS11);
        tapChangerStepsA.add(ratioStepAS12);
        tapChangerStepsA.add(ratioStepAS21);
        tapChangerStepsA.add(ratioStepAS22);
        tapChangerStepsA.add(ratioStepABad);

        List<TapChangerStepAttributes> tapChangerStepsB = new ArrayList<>();
        tapChangerStepsB.add(phaseStepBS21);
        tapChangerStepsB.add(phaseStepBS22);
        tapChangerStepsB.add(phaseStepBS31);
        tapChangerStepsB.add(phaseStepBBad);

        Map<OwnerInfo, List<TapChangerStepAttributes>> mapA = new HashMap<>();
        Map<OwnerInfo, List<TapChangerStepAttributes>> mapB = new HashMap<>();

        mapA.put(info3WTransformerA, tapChangerStepsA);
        mapB.put(info3WTransformerB, tapChangerStepsB);

        assertNull(res3WTransformerA.getAttributes().getLeg(1).getRatioTapChangerAttributes().getSteps());
        assertNull(res3WTransformerA.getAttributes().getLeg(1).getPhaseTapChangerAttributes());
        assertNull(res3WTransformerA.getAttributes().getLeg(2).getRatioTapChangerAttributes());
        assertNull(res3WTransformerA.getAttributes().getLeg(2).getPhaseTapChangerAttributes());
        assertNull(res3WTransformerA.getAttributes().getLeg(3).getRatioTapChangerAttributes());
        assertNull(res3WTransformerA.getAttributes().getLeg(3).getPhaseTapChangerAttributes());

        assertNull(res3WTransformerB.getAttributes().getLeg(1).getRatioTapChangerAttributes());
        assertNull(res3WTransformerB.getAttributes().getLeg(1).getPhaseTapChangerAttributes());
        assertNull(res3WTransformerB.getAttributes().getLeg(2).getRatioTapChangerAttributes());
        assertNull(res3WTransformerB.getAttributes().getLeg(2).getPhaseTapChangerAttributes().getSteps());
        assertNull(res3WTransformerB.getAttributes().getLeg(3).getRatioTapChangerAttributes());
        assertNull(res3WTransformerB.getAttributes().getLeg(3).getPhaseTapChangerAttributes());

        networkStoreRepository.insertTapChangerStepsInEquipments(NETWORK_UUID, threeWTransformers, new HashMap<>());

        assertNull(res3WTransformerA.getAttributes().getLeg(1).getRatioTapChangerAttributes().getSteps());
        assertNull(res3WTransformerA.getAttributes().getLeg(1).getPhaseTapChangerAttributes());
        assertNull(res3WTransformerA.getAttributes().getLeg(2).getRatioTapChangerAttributes());
        assertNull(res3WTransformerA.getAttributes().getLeg(2).getPhaseTapChangerAttributes());
        assertNull(res3WTransformerA.getAttributes().getLeg(3).getRatioTapChangerAttributes());
        assertNull(res3WTransformerA.getAttributes().getLeg(3).getPhaseTapChangerAttributes());

        assertNull(res3WTransformerB.getAttributes().getLeg(1).getRatioTapChangerAttributes());
        assertNull(res3WTransformerB.getAttributes().getLeg(1).getPhaseTapChangerAttributes());
        assertNull(res3WTransformerB.getAttributes().getLeg(2).getRatioTapChangerAttributes());
        assertNull(res3WTransformerB.getAttributes().getLeg(2).getPhaseTapChangerAttributes().getSteps());
        assertNull(res3WTransformerB.getAttributes().getLeg(3).getRatioTapChangerAttributes());
        assertNull(res3WTransformerB.getAttributes().getLeg(3).getPhaseTapChangerAttributes());

        // in A
        assertThrows(IllegalArgumentException.class, () ->
            networkStoreRepository.insertTapChangerStepsInEquipments(NETWORK_UUID, threeWTransformers, mapA));
        assertNotNull(res3WTransformerA.getAttributes().getLeg(1).getRatioTapChangerAttributes().getSteps());
        assertNull(res3WTransformerA.getAttributes().getLeg(1).getPhaseTapChangerAttributes());
        assertEquals(2, res3WTransformerA.getAttributes().getLeg(1).getRatioTapChangerAttributes().getSteps().size());

        assertNotNull(res3WTransformerA.getAttributes().getLeg(2).getRatioTapChangerAttributes().getSteps());
        assertNull(res3WTransformerA.getAttributes().getLeg(2).getPhaseTapChangerAttributes());
        assertEquals(2, res3WTransformerA.getAttributes().getLeg(2).getRatioTapChangerAttributes().getSteps().size());

        // in B
        assertThrows(IllegalArgumentException.class, () ->
            networkStoreRepository.insertTapChangerStepsInEquipments(NETWORK_UUID, threeWTransformers, mapB));
        assertNull(res3WTransformerB.getAttributes().getLeg(1).getPhaseTapChangerAttributes());
        assertNull(res3WTransformerB.getAttributes().getLeg(1).getRatioTapChangerAttributes());

        assertNotNull(res3WTransformerB.getAttributes().getLeg(2).getPhaseTapChangerAttributes().getSteps());
        assertNull(res3WTransformerB.getAttributes().getLeg(2).getRatioTapChangerAttributes());
        assertEquals(2, res3WTransformerB.getAttributes().getLeg(2).getPhaseTapChangerAttributes().getSteps().size());

        assertNotNull(res3WTransformerB.getAttributes().getLeg(3).getPhaseTapChangerAttributes().getSteps());
        assertNull(res3WTransformerB.getAttributes().getLeg(3).getRatioTapChangerAttributes());
        assertEquals(1, res3WTransformerB.getAttributes().getLeg(3).getPhaseTapChangerAttributes().getSteps().size());
    }

    @Test
    void test() {
        NetworkAttributes networkAttributes = new NetworkAttributes();
        networkAttributes.setUuid(NETWORK_UUID);
        networkStoreRepository.createNetworks(List.of(Resource.networkBuilder().attributes(networkAttributes).id("testId1").build()));

        String loadId = "load1";
        String lineId = "line1";
        Resource<LineAttributes> line1 = Resource.lineBuilder()
                .id(lineId)
                .attributes(LineAttributes.builder()
                        .voltageLevelId1("vl1")
                        .voltageLevelId2("vl2")
                        .build())
                .build();
        Resource<LoadAttributes> load1 = Resource.loadBuilder()
                .id(loadId)
                .attributes(LoadAttributes.builder()
                        .voltageLevelId("vl1")
                        .build())
                .build();
        networkStoreRepository.createLines(NETWORK_UUID, List.of(line1));
        networkStoreRepository.createLoads(NETWORK_UUID, List.of(load1));
        List<String> identifiablesIds = networkStoreRepository.getIdentifiablesIds(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM);
        assertEquals(List.of(loadId, lineId), identifiablesIds);

        networkStoreRepository.deleteLoads(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, List.of(loadId));
        networkStoreRepository.deleteLines(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, List.of(lineId));
        assertTrue(networkStoreRepository.getLoad(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, loadId).isEmpty());
        assertTrue(networkStoreRepository.getLine(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, lineId).isEmpty());
    }

    @Test
    void testRegulatingPointForGenerator() {
        NetworkAttributes networkAttributes = new NetworkAttributes();
        networkAttributes.setUuid(NETWORK_UUID);
        networkStoreRepository.createNetworks(List.of(Resource.networkBuilder().attributes(networkAttributes).id("testId1").build()));

        String generatorId = "gen1";
        Resource<GeneratorAttributes> gen = Resource.generatorBuilder()
            .id(generatorId)
            .attributes(GeneratorAttributes.builder()
                    .voltageLevelId("vl1")
                    .name(generatorId)
                    .voltageRegulation(VoltageRegulationNetworkStoreAttributes.builder()
                        .localTerminal(TerminalRefAttributes.builder().connectableId(generatorId).build())
                        .regulatedResourceType(ResourceType.GENERATOR)
                        .regulatingEquipmentId(generatorId)
                        .regulatingTerminal(TerminalRefAttributes.builder().connectableId(generatorId).build())
                        .targetValue(225)
                        .targetDeadband(0.1)
                        .slope(2.5)
                        .build())
                    .build())
            .build();
        networkStoreRepository.createGenerators(NETWORK_UUID, List.of(gen));
        String loadId = "load1";
        Resource<LoadAttributes> load1 = Resource.loadBuilder()
            .id(loadId)
            .attributes(LoadAttributes.builder()
                .voltageLevelId("vl1")
                .build())
            .build();
        networkStoreRepository.createLoads(NETWORK_UUID, List.of(load1));

        Optional<Resource<GeneratorAttributes>> generator = networkStoreRepository.getGenerator(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, generatorId);
        assertTrue(generator.isPresent());
        assertEquals(generatorId, generator.get().getAttributes().getVoltageRegulation().getRegulatingEquipmentId());
        assertNull(generator.get().getAttributes().getVoltageRegulation().getRegulatingTerminal().getSide());
        assertNull(generator.get().getAttributes().getVoltageRegulation().getRegulationMode());
        assertEquals(generatorId, generator.get().getAttributes().getVoltageRegulation().getLocalTerminal().getConnectableId());
        assertNull(generator.get().getAttributes().getVoltageRegulation().getLocalTerminal().getSide());
        assertEquals(225, generator.get().getAttributes().getVoltageRegulation().getTargetValue());
        assertEquals(0.1, generator.get().getAttributes().getVoltageRegulation().getTargetDeadband());
        assertEquals(2.5, generator.get().getAttributes().getVoltageRegulation().getSlope());
        assertEquals(1, generator.get().getAttributes().getRegulatingEquipments().size());
        assertTrue(generator.get().getAttributes().getRegulatingEquipments().contains(new RegulatingEquipmentIdentifier(generatorId, ResourceType.GENERATOR)));

        // get vl generator
        List<Resource<GeneratorAttributes>> generatorList = networkStoreRepository.getVoltageLevelGenerators(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, "vl1");
        assertEquals(1, generatorList.size());
        Resource<GeneratorAttributes> generatorVl = generatorList.get(0);
        assertEquals(generatorId, generatorVl.getAttributes().getVoltageRegulation().getRegulatingEquipmentId());
        assertEquals(generatorId, generatorVl.getAttributes().getVoltageRegulation().getRegulatingTerminal().getConnectableId());
        assertNull(generatorVl.getAttributes().getVoltageRegulation().getRegulatingTerminal().getSide());
        assertNull(generatorVl.getAttributes().getVoltageRegulation().getRegulationMode());
        assertEquals(generatorId, generatorVl.getAttributes().getVoltageRegulation().getLocalTerminal().getConnectableId());
        assertNull(generatorVl.getAttributes().getVoltageRegulation().getLocalTerminal().getSide());
        assertEquals(225, generatorVl.getAttributes().getVoltageRegulation().getTargetValue());

        // update
        Resource<GeneratorAttributes> updatedGen = Resource.generatorBuilder()
            .id(generatorId)
            .variantNum(Resource.INITIAL_VARIANT_NUM)
            .attributes(GeneratorAttributes.builder()
                .voltageLevelId("vl1")
                .name(generatorId)
                .voltageRegulation(VoltageRegulationNetworkStoreAttributes.builder()
                        .localTerminal(TerminalRefAttributes.builder().connectableId(generatorId).build())
                        .regulatingEquipmentId(generatorId)
                        .regulatingTerminal(TerminalRefAttributes.builder().connectableId(loadId).build())
                        .regulatedResourceType(ResourceType.LOAD)
                        .targetValue(220)
                        .targetDeadband(0.2)
                        .slope(3)
                        .build())
                .build())
            .build();
        networkStoreRepository.updateGenerators(NETWORK_UUID, List.of(updatedGen));

        Optional<Resource<GeneratorAttributes>> generatorResult = networkStoreRepository.getGenerator(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, generatorId);
        assertTrue(generatorResult.isPresent());
        assertEquals(loadId, generatorResult.get().getAttributes().getVoltageRegulation().getRegulatingTerminal().getConnectableId());
        assertNull(generatorResult.get().getAttributes().getVoltageRegulation().getRegulatingTerminal().getSide());
        assertNull(generatorResult.get().getAttributes().getVoltageRegulation().getRegulationMode());
        assertEquals(generatorId, generatorResult.get().getAttributes().getVoltageRegulation().getLocalTerminal().getConnectableId());
        assertNull(generatorResult.get().getAttributes().getVoltageRegulation().getLocalTerminal().getSide());
        assertEquals(220, generatorResult.get().getAttributes().getVoltageRegulation().getTargetValue());
        assertEquals(0.2, generatorResult.get().getAttributes().getVoltageRegulation().getTargetDeadband());
        assertEquals(3, generatorResult.get().getAttributes().getVoltageRegulation().getSlope());
        assertTrue(generatorResult.get().getAttributes().getRegulatingEquipments().isEmpty());

        Optional<Resource<LoadAttributes>> loadResult = networkStoreRepository.getLoad(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, loadId);
        assertTrue(loadResult.isPresent());
        assertEquals(1, loadResult.get().getAttributes().getRegulatingEquipments().size());
        assertTrue(loadResult.get().getAttributes().getRegulatingEquipments().contains(new RegulatingEquipmentIdentifier(generatorId, ResourceType.GENERATOR)));

        // delete
        networkStoreRepository.deleteGenerators(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, List.of(generatorId));
        networkStoreRepository.deleteLoads(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, List.of(loadId));
        assertTrue(networkStoreRepository.getLoad(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, loadId).isEmpty());
        assertTrue(networkStoreRepository.getGenerator(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, generatorId).isEmpty());
    }

    @Test
    void testBatteryVoltageRegulationPersistence() {
        NetworkAttributes networkAttributes = new NetworkAttributes();
        networkAttributes.setUuid(NETWORK_UUID);
        networkStoreRepository.createNetworks(List.of(Resource.networkBuilder().attributes(networkAttributes).id("testId1").build()));

        String batteryId = "battery1";
        VoltageRegulationNetworkStoreAttributes voltageRegulation = VoltageRegulationNetworkStoreAttributes.builder()
            .regulatingEquipmentId(batteryId)
            .regulatedResourceType(ResourceType.BATTERY)
            .regulationMode(RegulationMode.VOLTAGE.toString())
            .targetValue(225)
            .targetDeadband(0.1)
            .slope(2.5)
            .build();
        Resource<BatteryAttributes> battery = Resource.batteryBuilder()
            .id(batteryId)
            .attributes(BatteryAttributes.builder()
                .voltageLevelId("vl1")
                .localTargetQ(10)
                .localTargetV(220)
                .voltageRegulation(voltageRegulation)
                .build())
            .build();
        networkStoreRepository.createBatteries(NETWORK_UUID, List.of(battery));

        BatteryAttributes storedAttributes = networkStoreRepository.getBattery(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, batteryId)
            .orElseThrow().getAttributes();
        assertEquals(10, storedAttributes.getLocalTargetQ());
        assertEquals(220, storedAttributes.getLocalTargetV());
        assertEquals(225, storedAttributes.getVoltageRegulation().getTargetValue());
        assertEquals(0.1, storedAttributes.getVoltageRegulation().getTargetDeadband());
        assertEquals(2.5, storedAttributes.getVoltageRegulation().getSlope());

        networkStoreRepository.deleteBatteries(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, List.of(batteryId));
        assertTrue(networkStoreRepository.getBattery(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, batteryId).isEmpty());
    }

    @Test
    void testOptionalVoltageRegulationPersistence() {
        NetworkAttributes networkAttributes = new NetworkAttributes();
        networkAttributes.setUuid(NETWORK_UUID);
        networkStoreRepository.createNetworks(List.of(Resource.networkBuilder().attributes(networkAttributes).id("testId1").build()));

        // no voltage regulation: no regulating point is stored and none is read back
        String batteryId = "battery1";
        Resource<BatteryAttributes> battery = Resource.batteryBuilder()
            .id(batteryId)
            .attributes(BatteryAttributes.builder()
                .voltageLevelId("vl1")
                .localTargetQ(10)
                .equivalent(true)
                .build())
            .build();
        networkStoreRepository.createBatteries(NETWORK_UUID, List.of(battery));

        BatteryAttributes storedAttributes = networkStoreRepository.getBattery(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, batteryId)
            .orElseThrow().getAttributes();
        assertNull(storedAttributes.getVoltageRegulation());
        assertTrue(storedAttributes.isEquivalent());
        assertTrue(networkStoreRepository.getRegulatingPoints(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, ResourceType.BATTERY).isEmpty());

        // local voltage regulation: the undefined target value, deadband and slope stay undefined
        battery.getAttributes().setVoltageRegulation(VoltageRegulationNetworkStoreAttributes.builder()
            .regulatingEquipmentId(batteryId)
            .regulatedResourceType(ResourceType.BATTERY)
            .regulationMode(RegulationMode.VOLTAGE.toString())
            .regulating(true)
            .targetValue(Double.NaN)
            .targetDeadband(Double.NaN)
            .slope(Double.NaN)
            .build());
        networkStoreRepository.updateBatteries(NETWORK_UUID, List.of(battery));

        storedAttributes = networkStoreRepository.getBattery(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, batteryId)
            .orElseThrow().getAttributes();
        assertTrue(storedAttributes.getVoltageRegulation().getRegulating());
        assertTrue(Double.isNaN(storedAttributes.getVoltageRegulation().getTargetValue()));
        assertTrue(Double.isNaN(storedAttributes.getVoltageRegulation().getTargetDeadband()));
        assertTrue(Double.isNaN(storedAttributes.getVoltageRegulation().getSlope()));

        // the removal of the voltage regulation is persisted
        battery.getAttributes().setVoltageRegulation(null);
        networkStoreRepository.updateBatteries(NETWORK_UUID, List.of(battery));

        storedAttributes = networkStoreRepository.getBattery(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, batteryId)
            .orElseThrow().getAttributes();
        assertNull(storedAttributes.getVoltageRegulation());
    }

    @Test
    void testRegulatingPointForShuntCompensator() {
        NetworkAttributes networkAttributes = new NetworkAttributes();
        networkAttributes.setUuid(NETWORK_UUID);
        networkStoreRepository.createNetworks(List.of(Resource.networkBuilder().attributes(networkAttributes).id("testId").build()));

        String shuntCompensatorId = "shunt1";
        Resource<ShuntCompensatorAttributes> shunt = Resource.shuntCompensatorBuilder()
            .id(shuntCompensatorId)
            .attributes(ShuntCompensatorAttributes.builder()
                .voltageLevelId("vl1")
                .name(shuntCompensatorId)
                .voltageRegulation(VoltageRegulationNetworkStoreAttributes.builder()
                    .localTerminal(TerminalRefAttributes.builder().connectableId(shuntCompensatorId).build())
                    .regulatedResourceType(ResourceType.SHUNT_COMPENSATOR)
                    .regulatingEquipmentId(shuntCompensatorId)
                    .regulatingTerminal(TerminalRefAttributes.builder().connectableId(shuntCompensatorId).build())
                    .build())
                .build())
            .build();
        networkStoreRepository.createShuntCompensators(NETWORK_UUID, List.of(shunt));
        String loadId = "load1";
        Resource<LoadAttributes> load1 = Resource.loadBuilder()
            .id(loadId)
            .attributes(LoadAttributes.builder()
                .voltageLevelId("vl1")
                .build())
            .build();
        networkStoreRepository.createLoads(NETWORK_UUID, List.of(load1));

        Optional<Resource<ShuntCompensatorAttributes>> shuntCompensator = networkStoreRepository.getShuntCompensator(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, shuntCompensatorId);
        assertTrue(shuntCompensator.isPresent());
        assertEquals(shuntCompensatorId, shuntCompensator.get().getAttributes().getVoltageRegulation().getRegulatingEquipmentId());
        assertNull(shuntCompensator.get().getAttributes().getVoltageRegulation().getRegulatingTerminal().getSide());
        assertNull(shuntCompensator.get().getAttributes().getVoltageRegulation().getRegulationMode());
        assertEquals(shuntCompensatorId, shuntCompensator.get().getAttributes().getVoltageRegulation().getLocalTerminal().getConnectableId());
        assertNull(shuntCompensator.get().getAttributes().getVoltageRegulation().getLocalTerminal().getSide());
        assertEquals(1, shuntCompensator.get().getAttributes().getRegulatingEquipments().size());
        assertTrue(shuntCompensator.get().getAttributes().getRegulatingEquipments().contains(new RegulatingEquipmentIdentifier(shuntCompensatorId, ResourceType.SHUNT_COMPENSATOR)));

        // get vl shunt
        List<Resource<ShuntCompensatorAttributes>> shuntCompensatorList = networkStoreRepository.getVoltageLevelShuntCompensators(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, "vl1");
        assertEquals(1, shuntCompensatorList.size());
        Resource<ShuntCompensatorAttributes> shuntCompensatorVl = shuntCompensatorList.get(0);
        assertEquals(shuntCompensatorId, shuntCompensatorVl.getAttributes().getVoltageRegulation().getRegulatingEquipmentId());
        assertEquals(shuntCompensatorId, shuntCompensatorVl.getAttributes().getVoltageRegulation().getRegulatingTerminal().getConnectableId());
        assertNull(shuntCompensatorVl.getAttributes().getVoltageRegulation().getRegulatingTerminal().getSide());
        assertNull(shuntCompensatorVl.getAttributes().getVoltageRegulation().getRegulationMode());
        assertEquals(shuntCompensatorId, shuntCompensatorVl.getAttributes().getVoltageRegulation().getLocalTerminal().getConnectableId());
        assertNull(shuntCompensatorVl.getAttributes().getVoltageRegulation().getLocalTerminal().getSide());

        // update
        Resource<ShuntCompensatorAttributes> updatedGen = Resource.shuntCompensatorBuilder()
            .id(shuntCompensatorId)
            .variantNum(Resource.INITIAL_VARIANT_NUM)
            .attributes(ShuntCompensatorAttributes.builder()
                .voltageLevelId("vl1")
                .name(shuntCompensatorId)
                .voltageRegulation(VoltageRegulationNetworkStoreAttributes.builder()
                        .localTerminal(TerminalRefAttributes.builder().connectableId(shuntCompensatorId).build())
                        .regulatingEquipmentId(shuntCompensatorId)
                        .regulatingTerminal(TerminalRefAttributes.builder().connectableId(loadId).build())
                    .regulatedResourceType(ResourceType.LOAD)
                    .build())
                .build())
            .build();
        networkStoreRepository.updateShuntCompensators(NETWORK_UUID, List.of(updatedGen));

        Optional<Resource<ShuntCompensatorAttributes>> shuntCompensatorResult = networkStoreRepository.getShuntCompensator(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, shuntCompensatorId);
        assertTrue(shuntCompensatorResult.isPresent());
        assertEquals(loadId, shuntCompensatorResult.get().getAttributes().getVoltageRegulation().getRegulatingTerminal().getConnectableId());
        assertNull(shuntCompensatorResult.get().getAttributes().getVoltageRegulation().getRegulatingTerminal().getSide());
        assertNull(shuntCompensatorResult.get().getAttributes().getVoltageRegulation().getRegulationMode());
        assertEquals(shuntCompensatorId, shuntCompensatorResult.get().getAttributes().getVoltageRegulation().getLocalTerminal().getConnectableId());
        assertNull(shuntCompensatorResult.get().getAttributes().getVoltageRegulation().getLocalTerminal().getSide());
        assertTrue(shuntCompensatorResult.get().getAttributes().getRegulatingEquipments().isEmpty());

        Optional<Resource<LoadAttributes>> loadResult = networkStoreRepository.getLoad(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, loadId);
        assertTrue(loadResult.isPresent());
        assertEquals(1, loadResult.get().getAttributes().getRegulatingEquipments().size());
        assertTrue(loadResult.get().getAttributes().getRegulatingEquipments().contains(new RegulatingEquipmentIdentifier(shuntCompensatorId, ResourceType.SHUNT_COMPENSATOR)));

        // delete
        networkStoreRepository.deleteShuntCompensators(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, List.of(shuntCompensatorId));
        networkStoreRepository.deleteLoads(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, List.of(loadId));
        assertTrue(networkStoreRepository.getLoad(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, loadId).isEmpty());
        assertTrue(networkStoreRepository.getShuntCompensator(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, shuntCompensatorId).isEmpty());
    }

    @Test
    void testRegulatingPointForStaticVarCompensator() {
        NetworkAttributes networkAttributes = new NetworkAttributes();
        networkAttributes.setUuid(NETWORK_UUID);
        networkStoreRepository.createNetworks(List.of(Resource.networkBuilder().attributes(networkAttributes).id("testId1").build()));

        String staticVarCompensatorId = "svc1";
        Resource<StaticVarCompensatorAttributes> staticVarCompensator = Resource.staticVarCompensatorBuilder()
            .id(staticVarCompensatorId)
            .attributes(StaticVarCompensatorAttributes.builder()
                .voltageLevelId("vl1")
                .name(staticVarCompensatorId)
                .voltageRegulation(VoltageRegulationNetworkStoreAttributes.builder()
                    .localTerminal(TerminalRefAttributes.builder().connectableId(staticVarCompensatorId).build())
                    .regulatedResourceType(ResourceType.STATIC_VAR_COMPENSATOR)
                    .regulationMode(RegulationMode.VOLTAGE.toString())
                    .regulatingEquipmentId(staticVarCompensatorId)
                    .regulatingTerminal(TerminalRefAttributes.builder().connectableId(staticVarCompensatorId).build())
                    .build())
                .build())
            .build();
        networkStoreRepository.createStaticVarCompensators(NETWORK_UUID, List.of(staticVarCompensator));
        String loadId = "load1";
        Resource<LoadAttributes> load1 = Resource.loadBuilder()
            .id(loadId)
            .attributes(LoadAttributes.builder()
                .voltageLevelId("vl1")
                .build())
            .build();
        networkStoreRepository.createLoads(NETWORK_UUID, List.of(load1));

        Optional<Resource<StaticVarCompensatorAttributes>> staticVarCompensatorCreation = networkStoreRepository.getStaticVarCompensator(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM,
                staticVarCompensatorId);
        assertTrue(staticVarCompensatorCreation.isPresent());
        assertEquals(staticVarCompensatorId, staticVarCompensatorCreation.get().getAttributes().getVoltageRegulation().getRegulatingEquipmentId());
        assertNull(staticVarCompensatorCreation.get().getAttributes().getVoltageRegulation().getRegulatingTerminal().getSide());
        assertEquals(RegulationMode.VOLTAGE.toString(), staticVarCompensatorCreation.get().getAttributes().getVoltageRegulation().getRegulationMode());
        assertEquals(staticVarCompensatorId, staticVarCompensatorCreation.get().getAttributes().getVoltageRegulation().getLocalTerminal().getConnectableId());
        assertNull(staticVarCompensatorCreation.get().getAttributes().getVoltageRegulation().getLocalTerminal().getSide());
        assertEquals(1, staticVarCompensatorCreation.get().getAttributes().getRegulatingEquipments().size());
        assertTrue(staticVarCompensatorCreation.get().getAttributes().getRegulatingEquipments().contains(new RegulatingEquipmentIdentifier(staticVarCompensatorId,
                ResourceType.STATIC_VAR_COMPENSATOR)));

        // get vl svc
        List<Resource<StaticVarCompensatorAttributes>> staticVarCompensatorList = networkStoreRepository.getVoltageLevelStaticVarCompensators(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, "vl1");
        assertEquals(1, staticVarCompensatorList.size());
        Resource<StaticVarCompensatorAttributes> staticVarCompensatorVl = staticVarCompensatorList.get(0);
        assertEquals(staticVarCompensatorId, staticVarCompensatorVl.getAttributes().getVoltageRegulation().getRegulatingEquipmentId());
        assertEquals(staticVarCompensatorId, staticVarCompensatorVl.getAttributes().getVoltageRegulation().getRegulatingTerminal().getConnectableId());
        assertNull(staticVarCompensatorVl.getAttributes().getVoltageRegulation().getRegulatingTerminal().getSide());
        assertEquals(RegulationMode.VOLTAGE.toString(), staticVarCompensatorVl.getAttributes().getVoltageRegulation().getRegulationMode());
        assertEquals(staticVarCompensatorId, staticVarCompensatorVl.getAttributes().getVoltageRegulation().getLocalTerminal().getConnectableId());
        assertNull(staticVarCompensatorVl.getAttributes().getVoltageRegulation().getLocalTerminal().getSide());

        // update
        Resource<StaticVarCompensatorAttributes> updatedGen = Resource.staticVarCompensatorBuilder()
            .id(staticVarCompensatorId)
            .variantNum(Resource.INITIAL_VARIANT_NUM)
            .attributes(StaticVarCompensatorAttributes.builder()
                .voltageLevelId("vl1")
                .name(staticVarCompensatorId)
                .voltageRegulation(VoltageRegulationNetworkStoreAttributes.builder()
                        .localTerminal(TerminalRefAttributes.builder().connectableId(staticVarCompensatorId).build())
                        .regulatingEquipmentId(staticVarCompensatorId)
                        .regulatingTerminal(TerminalRefAttributes.builder().connectableId(loadId).build())
                    .regulatedResourceType(ResourceType.LOAD)
                    .regulationMode(RegulationMode.REACTIVE_POWER.toString())
                    .build())
                .build())
            .build();
        networkStoreRepository.updateStaticVarCompensators(NETWORK_UUID, List.of(updatedGen));

        Optional<Resource<StaticVarCompensatorAttributes>> staticVarCompensatorResult = networkStoreRepository.getStaticVarCompensator(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM,
                staticVarCompensatorId);
        assertTrue(staticVarCompensatorResult.isPresent());
        assertEquals(loadId, staticVarCompensatorResult.get().getAttributes().getVoltageRegulation().getRegulatingTerminal().getConnectableId());
        assertNull(staticVarCompensatorResult.get().getAttributes().getVoltageRegulation().getRegulatingTerminal().getSide());
        assertEquals(RegulationMode.REACTIVE_POWER.toString(), staticVarCompensatorResult.get().getAttributes().getVoltageRegulation().getRegulationMode());
        assertEquals(staticVarCompensatorId, staticVarCompensatorResult.get().getAttributes().getVoltageRegulation().getLocalTerminal().getConnectableId());
        assertNull(staticVarCompensatorResult.get().getAttributes().getVoltageRegulation().getLocalTerminal().getSide());
        assertTrue(staticVarCompensatorResult.get().getAttributes().getRegulatingEquipments().isEmpty());

        Optional<Resource<LoadAttributes>> loadResult = networkStoreRepository.getLoad(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, loadId);
        assertTrue(loadResult.isPresent());
        assertEquals(1, loadResult.get().getAttributes().getRegulatingEquipments().size());
        assertTrue(loadResult.get().getAttributes().getRegulatingEquipments().contains(new RegulatingEquipmentIdentifier(staticVarCompensatorId, ResourceType.STATIC_VAR_COMPENSATOR)));

        // delete
        networkStoreRepository.deleteStaticVarCompensators(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, List.of(staticVarCompensatorId));
        networkStoreRepository.deleteLoads(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, List.of(loadId));
        assertTrue(networkStoreRepository.getLoad(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, loadId).isEmpty());
        assertTrue(networkStoreRepository.getStaticVarCompensator(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, staticVarCompensatorId).isEmpty());
    }

    @Test
    void testRegulatingPointForVSC() {
        NetworkAttributes networkAttributes = new NetworkAttributes();
        networkAttributes.setUuid(NETWORK_UUID);
        networkStoreRepository.createNetworks(List.of(Resource.networkBuilder().attributes(networkAttributes).id("testId1").build()));

        String vscId = "vsc1";
        Resource<VscConverterStationAttributes> staticVarCompensator = Resource.vscConverterStationBuilder()
            .id(vscId)
            .attributes(VscConverterStationAttributes.builder()
                .voltageLevelId("vl1")
                .name(vscId)
                .voltageRegulation(VoltageRegulationNetworkStoreAttributes.builder()
                    .localTerminal(TerminalRefAttributes.builder().connectableId(vscId).build())
                    .regulatedResourceType(ResourceType.VSC_CONVERTER_STATION)
                    .regulatingEquipmentId(vscId)
                    .regulatingTerminal(TerminalRefAttributes.builder().connectableId(vscId).build())
                    .build())
                .build())
            .build();
        networkStoreRepository.createVscConverterStations(NETWORK_UUID, List.of(staticVarCompensator));
        String loadId = "load1";
        Resource<LoadAttributes> load1 = Resource.loadBuilder()
            .id(loadId)
            .attributes(LoadAttributes.builder()
                .voltageLevelId("vl1")
                .build())
            .build();
        networkStoreRepository.createLoads(NETWORK_UUID, List.of(load1));

        Optional<Resource<VscConverterStationAttributes>> vscCreation = networkStoreRepository.getVscConverterStation(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, vscId);
        assertTrue(vscCreation.isPresent());
        assertEquals(vscId, vscCreation.get().getAttributes().getVoltageRegulation().getRegulatingEquipmentId());
        assertNull(vscCreation.get().getAttributes().getVoltageRegulation().getRegulatingTerminal().getSide());
        assertNull(vscCreation.get().getAttributes().getVoltageRegulation().getRegulationMode());
        assertEquals(vscId, vscCreation.get().getAttributes().getVoltageRegulation().getLocalTerminal().getConnectableId());
        assertNull(vscCreation.get().getAttributes().getVoltageRegulation().getLocalTerminal().getSide());
        assertEquals(1, vscCreation.get().getAttributes().getRegulatingEquipments().size());
        assertTrue(vscCreation.get().getAttributes().getRegulatingEquipments().contains(new RegulatingEquipmentIdentifier(vscId, ResourceType.VSC_CONVERTER_STATION)));

        // get vl svc
        List<Resource<VscConverterStationAttributes>> vscList = networkStoreRepository.getVoltageLevelVscConverterStations(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, "vl1");
        assertEquals(1, vscList.size());
        Resource<VscConverterStationAttributes> vscVl = vscList.get(0);
        assertEquals(vscId, vscVl.getAttributes().getVoltageRegulation().getRegulatingEquipmentId());
        assertEquals(vscId, vscVl.getAttributes().getVoltageRegulation().getRegulatingTerminal().getConnectableId());
        assertNull(vscVl.getAttributes().getVoltageRegulation().getRegulatingTerminal().getSide());
        assertNull(vscVl.getAttributes().getVoltageRegulation().getRegulationMode());
        assertEquals(vscId, vscVl.getAttributes().getVoltageRegulation().getLocalTerminal().getConnectableId());
        assertNull(vscVl.getAttributes().getVoltageRegulation().getLocalTerminal().getSide());

        // update
        Resource<VscConverterStationAttributes> updatedGen = Resource.vscConverterStationBuilder()
            .id(vscId)
            .variantNum(Resource.INITIAL_VARIANT_NUM)
            .attributes(VscConverterStationAttributes.builder()
                .voltageLevelId("vl1")
                .name(vscId)
                .voltageRegulation(VoltageRegulationNetworkStoreAttributes.builder()
                        .localTerminal(TerminalRefAttributes.builder().connectableId(vscId).build())
                        .regulatingEquipmentId(vscId)
                        .regulatingTerminal(TerminalRefAttributes.builder().connectableId(loadId).build())
                    .regulatedResourceType(ResourceType.LOAD)
                    .build())
                .build())
            .build();
        networkStoreRepository.updateVscConverterStations(NETWORK_UUID, List.of(updatedGen));

        Optional<Resource<VscConverterStationAttributes>> vscResult = networkStoreRepository.getVscConverterStation(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, vscId);
        assertTrue(vscResult.isPresent());
        assertEquals(loadId, vscResult.get().getAttributes().getVoltageRegulation().getRegulatingTerminal().getConnectableId());
        assertNull(vscResult.get().getAttributes().getVoltageRegulation().getRegulatingTerminal().getSide());
        assertNull(vscResult.get().getAttributes().getVoltageRegulation().getRegulationMode());
        assertEquals(vscId, vscResult.get().getAttributes().getVoltageRegulation().getLocalTerminal().getConnectableId());
        assertNull(vscResult.get().getAttributes().getVoltageRegulation().getLocalTerminal().getSide());
        assertTrue(vscResult.get().getAttributes().getRegulatingEquipments().isEmpty());

        Optional<Resource<LoadAttributes>> loadResult = networkStoreRepository.getLoad(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, loadId);
        assertTrue(loadResult.isPresent());
        assertEquals(1, loadResult.get().getAttributes().getRegulatingEquipments().size());
        assertTrue(loadResult.get().getAttributes().getRegulatingEquipments().contains(new RegulatingEquipmentIdentifier(vscId, ResourceType.VSC_CONVERTER_STATION)));

        // delete
        networkStoreRepository.deleteVscConverterStations(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, List.of(vscId));
        networkStoreRepository.deleteLoads(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, List.of(loadId));
        assertTrue(networkStoreRepository.getLoad(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, loadId).isEmpty());
        assertTrue(networkStoreRepository.getVscConverterStation(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, vscId).isEmpty());
    }

    @Test
    void testRegulatingPointForTwoWindingsTransformers() {
        NetworkAttributes networkAttributes = new NetworkAttributes();
        networkAttributes.setUuid(NETWORK_UUID);
        networkStoreRepository.createNetworks(List.of(Resource.networkBuilder().attributes(networkAttributes).id("testId1").build()));
        String twtId = "twt1";
        Resource<TwoWindingsTransformerAttributes> twt = Resource.twoWindingsTransformerBuilder()
            .id(twtId)
            .attributes(TwoWindingsTransformerAttributes.builder()
                .voltageLevelId1("vl1")
                .voltageLevelId2("vl2")
                .name(twtId)
                .ratioTapChangerAttributes(RatioTapChangerAttributes.builder()
                    .voltageRegulation(VoltageRegulationNetworkStoreAttributes.builder()
                        .regulatingResourceType(ResourceType.TWO_WINDINGS_TRANSFORMER)
                        .regulatingTapChangerType(RegulatingTapChangerType.RATIO_TAP_CHANGER)
                        .regulatedResourceType(ResourceType.TWO_WINDINGS_TRANSFORMER)
                        .regulatingEquipmentId(twtId)
                        .regulatingTerminal(TerminalRefAttributes.builder().connectableId(twtId).build())
                        .build())
                    .build())
                .phaseTapChangerAttributes(PhaseTapChangerAttributes.builder()
                    .regulatingPoint(RegulatingPointAttributes.builder()
                        .regulatingResourceType(ResourceType.TWO_WINDINGS_TRANSFORMER)
                        .regulatingTapChangerType(RegulatingTapChangerType.PHASE_TAP_CHANGER)
                        .regulatedResourceType(ResourceType.TWO_WINDINGS_TRANSFORMER)
                        .regulatingEquipmentId(twtId)
                        .regulatingTerminal(TerminalRefAttributes.builder().connectableId(twtId).build())
                        .build())
                    .build())
                .build())
            .build();
        networkStoreRepository.createTwoWindingsTransformers(NETWORK_UUID, List.of(twt));
        String loadId = "load1";
        Resource<LoadAttributes> load1 = Resource.loadBuilder()
            .id(loadId)
            .attributes(LoadAttributes.builder()
                .voltageLevelId("vl1")
                .build())
            .build();
        networkStoreRepository.createLoads(NETWORK_UUID, List.of(load1));

        Optional<Resource<TwoWindingsTransformerAttributes>> twoWindingsTransformer = networkStoreRepository.getTwoWindingsTransformer(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, twtId);
        assertTrue(twoWindingsTransformer.isPresent());
        // ratio tap changer regulation
        assertEquals(twtId, twoWindingsTransformer.get().getAttributes().getRatioTapChangerAttributes().getVoltageRegulation().getRegulatingEquipmentId());
        assertNull(twoWindingsTransformer.get().getAttributes().getRatioTapChangerAttributes().getVoltageRegulation().getRegulatingTerminal().getSide());
        assertNull(twoWindingsTransformer.get().getAttributes().getRatioTapChangerAttributes().getVoltageRegulation().getRegulationMode());
        assertNull(twoWindingsTransformer.get().getAttributes().getRatioTapChangerAttributes().getVoltageRegulation().getLocalTerminal());

        // phase tap changer regulation
        assertEquals(twtId, twoWindingsTransformer.get().getAttributes().getPhaseTapChangerAttributes().getRegulatingPoint().getRegulatingEquipmentId());
        assertNull(twoWindingsTransformer.get().getAttributes().getPhaseTapChangerAttributes().getRegulatingPoint().getRegulatingTerminal().getSide());
        assertNull(twoWindingsTransformer.get().getAttributes().getPhaseTapChangerAttributes().getRegulatingPoint().getRegulationMode());
        assertNull(twoWindingsTransformer.get().getAttributes().getPhaseTapChangerAttributes().getRegulatingPoint().getLocalTerminal());

        // get vl twt
        List<Resource<TwoWindingsTransformerAttributes>> twtList = networkStoreRepository.getVoltageLevelTwoWindingsTransformers(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, "vl1");
        assertEquals(1, twtList.size());
        Resource<TwoWindingsTransformerAttributes> twtVl = twtList.get(0);

        // ratio tap changer regulation
        assertEquals(twtId, twtVl.getAttributes().getRatioTapChangerAttributes().getVoltageRegulation().getRegulatingEquipmentId());
        assertEquals(twtId, twtVl.getAttributes().getRatioTapChangerAttributes().getVoltageRegulation().getRegulatingTerminal().getConnectableId());
        assertNull(twtVl.getAttributes().getRatioTapChangerAttributes().getVoltageRegulation().getRegulatingTerminal().getSide());
        assertNull(twtVl.getAttributes().getRatioTapChangerAttributes().getVoltageRegulation().getRegulationMode());
        assertNull(twtVl.getAttributes().getRatioTapChangerAttributes().getVoltageRegulation().getLocalTerminal());

        // phase tap changer regulation
        assertEquals(twtId, twtVl.getAttributes().getPhaseTapChangerAttributes().getRegulatingPoint().getRegulatingEquipmentId());
        assertEquals(twtId, twtVl.getAttributes().getPhaseTapChangerAttributes().getRegulatingPoint().getRegulatingTerminal().getConnectableId());
        assertNull(twtVl.getAttributes().getPhaseTapChangerAttributes().getRegulatingPoint().getRegulatingTerminal().getSide());
        assertNull(twtVl.getAttributes().getPhaseTapChangerAttributes().getRegulatingPoint().getRegulationMode());
        assertNull(twtVl.getAttributes().getPhaseTapChangerAttributes().getRegulatingPoint().getLocalTerminal());

        Resource<TwoWindingsTransformerAttributes> updatedTwt = Resource.twoWindingsTransformerBuilder()
            .id(twtId)
            .variantNum(Resource.INITIAL_VARIANT_NUM)
            .attributes(TwoWindingsTransformerAttributes.builder()
                .voltageLevelId1("vl1")
                .voltageLevelId1("vl2")
                .name(twtId)
                .ratioTapChangerAttributes(RatioTapChangerAttributes.builder()
                    .voltageRegulation(VoltageRegulationNetworkStoreAttributes.builder()
                        .regulatingTerminal(TerminalRefAttributes.builder().connectableId(loadId).build())
                        .regulatedResourceType(ResourceType.LOAD)
                        .build())
                    .build())
                .phaseTapChangerAttributes(PhaseTapChangerAttributes.builder()
                    .regulatingPoint(RegulatingPointAttributes.builder()
                        .regulatingTerminal(TerminalRefAttributes.builder().connectableId(loadId).build())
                        .regulatedResourceType(ResourceType.LOAD)
                        .build())
                    .build())
                .build())
            .build();
        networkStoreRepository.updateTwoWindingsTransformers(NETWORK_UUID, List.of(updatedTwt));

        Optional<Resource<TwoWindingsTransformerAttributes>> twtResult = networkStoreRepository.getTwoWindingsTransformer(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, twtId);
        assertTrue(twtResult.isPresent());
        // ratio tap changer
        assertEquals(loadId, twtResult.get().getAttributes().getRatioTapChangerAttributes().getVoltageRegulation().getRegulatingTerminal().getConnectableId());
        assertNull(twtResult.get().getAttributes().getRatioTapChangerAttributes().getVoltageRegulation().getRegulatingTerminal().getSide());
        assertNull(twtResult.get().getAttributes().getRatioTapChangerAttributes().getVoltageRegulation().getRegulationMode());
        assertNull(twtResult.get().getAttributes().getRatioTapChangerAttributes().getVoltageRegulation().getLocalTerminal());
        // phase tap changer
        assertEquals(loadId, twtResult.get().getAttributes().getPhaseTapChangerAttributes().getRegulatingPoint().getRegulatingTerminal().getConnectableId());
        assertNull(twtResult.get().getAttributes().getPhaseTapChangerAttributes().getRegulatingPoint().getRegulatingTerminal().getSide());
        assertNull(twtResult.get().getAttributes().getPhaseTapChangerAttributes().getRegulatingPoint().getRegulationMode());
        assertNull(twtResult.get().getAttributes().getPhaseTapChangerAttributes().getRegulatingPoint().getLocalTerminal());

        assertTrue(twtResult.get().getAttributes().getRegulatingEquipments().isEmpty());

        Optional<Resource<LoadAttributes>> loadResult = networkStoreRepository.getLoad(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, loadId);
        assertTrue(loadResult.isPresent());
        assertEquals(2, loadResult.get().getAttributes().getRegulatingEquipments().size());
        assertTrue(loadResult.get().getAttributes().getRegulatingEquipments().contains(new RegulatingEquipmentIdentifier(twtId, ResourceType.TWO_WINDINGS_TRANSFORMER,
                RegulatingTapChangerType.RATIO_TAP_CHANGER)));
        assertTrue(loadResult.get().getAttributes().getRegulatingEquipments().contains(new RegulatingEquipmentIdentifier(twtId, ResourceType.TWO_WINDINGS_TRANSFORMER,
                RegulatingTapChangerType.PHASE_TAP_CHANGER)));

        // delete
        networkStoreRepository.deleteTwoWindingsTransformers(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, Collections.singletonList(twtId));
        networkStoreRepository.deleteLoads(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, Collections.singletonList(loadId));
        assertTrue(networkStoreRepository.getLoad(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, loadId).isEmpty());
        assertTrue(networkStoreRepository.getTwoWindingsTransformer(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, twtId).isEmpty());
    }

    @Test
    void testRegulatingPointForThreeWindingsTransformers() {
        NetworkAttributes networkAttributes = new NetworkAttributes();
        networkAttributes.setUuid(NETWORK_UUID);
        networkStoreRepository.createNetworks(List.of(Resource.networkBuilder().attributes(networkAttributes).id("testId1").build()));
        String twtId = "twt1";
        Resource<ThreeWindingsTransformerAttributes> twt = Resource.threeWindingsTransformerBuilder()
            .id(twtId)
            .attributes(ThreeWindingsTransformerAttributes.builder()
                .name(twtId)
                .leg1(LegAttributes.builder()
                    .voltageLevelId("vl1")
                    .ratioTapChangerAttributes(RatioTapChangerAttributes.builder()
                        .voltageRegulation(VoltageRegulationNetworkStoreAttributes.builder()
                            .regulatingResourceType(ResourceType.THREE_WINDINGS_TRANSFORMER)
                            .regulatingTapChangerType(RegulatingTapChangerType.RATIO_TAP_CHANGER_SIDE_ONE)
                            .regulatedResourceType(ResourceType.THREE_WINDINGS_TRANSFORMER)
                            .regulatingEquipmentId(twtId)
                            .regulatingTerminal(TerminalRefAttributes.builder().connectableId(twtId).build())
                            .build())
                        .build())
                    .phaseTapChangerAttributes(PhaseTapChangerAttributes.builder()
                        .regulatingPoint(RegulatingPointAttributes.builder()
                            .regulatingResourceType(ResourceType.THREE_WINDINGS_TRANSFORMER)
                            .regulatingTapChangerType(RegulatingTapChangerType.PHASE_TAP_CHANGER_SIDE_ONE)
                            .regulatedResourceType(ResourceType.THREE_WINDINGS_TRANSFORMER)
                            .regulatingEquipmentId(twtId)
                            .regulatingTerminal(TerminalRefAttributes.builder().connectableId(twtId).build())
                            .build())
                        .build())
                    .build())
                .leg2(LegAttributes.builder()
                    .phaseTapChangerAttributes(PhaseTapChangerAttributes.builder()
                        .regulatingPoint(RegulatingPointAttributes.builder()
                            .regulatingResourceType(ResourceType.THREE_WINDINGS_TRANSFORMER)
                            .regulatingTapChangerType(RegulatingTapChangerType.PHASE_TAP_CHANGER_SIDE_TWO)
                            .regulatedResourceType(ResourceType.THREE_WINDINGS_TRANSFORMER)
                            .regulatingEquipmentId(twtId)
                            .regulatingTerminal(TerminalRefAttributes.builder().connectableId(twtId).build())
                            .build())
                        .build())
                    .build())
                .leg3(LegAttributes.builder()
                    .build())
                .build())
            .build();
        networkStoreRepository.createThreeWindingsTransformers(NETWORK_UUID, List.of(twt));
        String loadId = "load1";
        Resource<LoadAttributes> load1 = Resource.loadBuilder()
            .id(loadId)
            .attributes(LoadAttributes.builder()
                .voltageLevelId("vl1")
                .build())
            .build();
        networkStoreRepository.createLoads(NETWORK_UUID, List.of(load1));

        Optional<Resource<ThreeWindingsTransformerAttributes>> threeWindingsTransformer = networkStoreRepository.getThreeWindingsTransformer(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, twtId);
        assertTrue(threeWindingsTransformer.isPresent());
        // leg 1
        // ratio tap changer regulation
        assertEquals(twtId, threeWindingsTransformer.get().getAttributes().getLeg1().getRatioTapChangerAttributes().getVoltageRegulation().getRegulatingEquipmentId());
        assertNull(threeWindingsTransformer.get().getAttributes().getLeg1().getRatioTapChangerAttributes().getVoltageRegulation().getRegulatingTerminal().getSide());
        assertNull(threeWindingsTransformer.get().getAttributes().getLeg1().getRatioTapChangerAttributes().getVoltageRegulation().getRegulationMode());
        assertNull(threeWindingsTransformer.get().getAttributes().getLeg1().getRatioTapChangerAttributes().getVoltageRegulation().getLocalTerminal());

        // phase tap changer regulation
        assertEquals(twtId, threeWindingsTransformer.get().getAttributes().getLeg1().getPhaseTapChangerAttributes().getRegulatingPoint().getRegulatingEquipmentId());
        assertNull(threeWindingsTransformer.get().getAttributes().getLeg1().getPhaseTapChangerAttributes().getRegulatingPoint().getRegulatingTerminal().getSide());
        assertNull(threeWindingsTransformer.get().getAttributes().getLeg1().getPhaseTapChangerAttributes().getRegulatingPoint().getRegulationMode());
        assertNull(threeWindingsTransformer.get().getAttributes().getLeg1().getPhaseTapChangerAttributes().getRegulatingPoint().getLocalTerminal());

        // leg 2
        assertEquals(twtId, threeWindingsTransformer.get().getAttributes().getLeg2().getPhaseTapChangerAttributes().getRegulatingPoint().getRegulatingEquipmentId());
        assertNull(threeWindingsTransformer.get().getAttributes().getLeg2().getPhaseTapChangerAttributes().getRegulatingPoint().getRegulatingTerminal().getSide());
        assertNull(threeWindingsTransformer.get().getAttributes().getLeg2().getPhaseTapChangerAttributes().getRegulatingPoint().getRegulationMode());
        assertNull(threeWindingsTransformer.get().getAttributes().getLeg2().getPhaseTapChangerAttributes().getRegulatingPoint().getLocalTerminal());

        // leg 3
        assertNull(threeWindingsTransformer.get().getAttributes().getLeg3().getPhaseTapChangerAttributes());
        assertNull(threeWindingsTransformer.get().getAttributes().getLeg3().getRatioTapChangerAttributes());

        // get vl twt
        List<Resource<ThreeWindingsTransformerAttributes>> twtList = networkStoreRepository.getVoltageLevelThreeWindingsTransformers(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, "vl1");
        assertEquals(1, twtList.size());
        Resource<ThreeWindingsTransformerAttributes> twtVl = twtList.get(0);

        // leg 1
        // ratio tap changer regulation
        assertEquals(twtId, twtVl.getAttributes().getLeg1().getRatioTapChangerAttributes().getVoltageRegulation().getRegulatingEquipmentId());
        assertEquals(twtId, twtVl.getAttributes().getLeg1().getRatioTapChangerAttributes().getVoltageRegulation().getRegulatingTerminal().getConnectableId());
        assertNull(twtVl.getAttributes().getLeg1().getRatioTapChangerAttributes().getVoltageRegulation().getRegulatingTerminal().getSide());
        assertNull(twtVl.getAttributes().getLeg1().getRatioTapChangerAttributes().getVoltageRegulation().getRegulationMode());
        assertNull(twtVl.getAttributes().getLeg1().getRatioTapChangerAttributes().getVoltageRegulation().getLocalTerminal());

        // phase tap changer regulation
        assertEquals(twtId, twtVl.getAttributes().getLeg1().getPhaseTapChangerAttributes().getRegulatingPoint().getRegulatingEquipmentId());
        assertEquals(twtId, twtVl.getAttributes().getLeg1().getPhaseTapChangerAttributes().getRegulatingPoint().getRegulatingTerminal().getConnectableId());
        assertNull(twtVl.getAttributes().getLeg1().getPhaseTapChangerAttributes().getRegulatingPoint().getRegulatingTerminal().getSide());
        assertNull(twtVl.getAttributes().getLeg1().getPhaseTapChangerAttributes().getRegulatingPoint().getRegulationMode());
        assertNull(twtVl.getAttributes().getLeg1().getPhaseTapChangerAttributes().getRegulatingPoint().getLocalTerminal());

        Resource<ThreeWindingsTransformerAttributes> updatedTwt = Resource.threeWindingsTransformerBuilder()
            .id(twtId)
            .variantNum(Resource.INITIAL_VARIANT_NUM)
            .attributes(ThreeWindingsTransformerAttributes.builder()
                .name(twtId)
                .leg1(LegAttributes.builder()
                    .voltageLevelId("vl1")
                    .ratioTapChangerAttributes(RatioTapChangerAttributes.builder()
                        .voltageRegulation(VoltageRegulationNetworkStoreAttributes.builder()
                            .regulatingResourceType(ResourceType.THREE_WINDINGS_TRANSFORMER)
                            .regulatingTapChangerType(RegulatingTapChangerType.RATIO_TAP_CHANGER_SIDE_ONE)
                            .regulatedResourceType(ResourceType.LOAD)
                            .regulatingEquipmentId(twtId)
                            .regulatingTerminal(TerminalRefAttributes.builder().connectableId(loadId).build())
                            .build())
                        .build())
                    .phaseTapChangerAttributes(PhaseTapChangerAttributes.builder()
                        .regulatingPoint(RegulatingPointAttributes.builder()
                            .regulatingResourceType(ResourceType.THREE_WINDINGS_TRANSFORMER)
                            .regulatingTapChangerType(RegulatingTapChangerType.PHASE_TAP_CHANGER_SIDE_ONE)
                            .regulatedResourceType(ResourceType.LOAD)
                            .regulatingEquipmentId(twtId)
                            .regulatingTerminal(TerminalRefAttributes.builder().connectableId(loadId).build())
                            .build())
                        .build())
                    .build())
                .leg2(LegAttributes.builder()
                    .phaseTapChangerAttributes(PhaseTapChangerAttributes.builder()
                        .regulatingPoint(RegulatingPointAttributes.builder()
                            .regulatingResourceType(ResourceType.THREE_WINDINGS_TRANSFORMER)
                            .regulatingTapChangerType(RegulatingTapChangerType.PHASE_TAP_CHANGER_SIDE_TWO)
                            .regulatedResourceType(ResourceType.LOAD)
                            .regulatingEquipmentId(twtId)
                            .regulatingTerminal(TerminalRefAttributes.builder().connectableId(loadId).build())
                            .build())
                        .build())
                    .build())
                .leg3(LegAttributes.builder()
                    .build())
                .build())
            .build();
        networkStoreRepository.updateThreeWindingsTransformers(NETWORK_UUID, List.of(updatedTwt));

        Optional<Resource<ThreeWindingsTransformerAttributes>> twtResult = networkStoreRepository.getThreeWindingsTransformer(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, twtId);
        assertTrue(twtResult.isPresent());
        // ratio tap changer side 1
        assertEquals(loadId, twtResult.get().getAttributes().getLeg1().getRatioTapChangerAttributes().getVoltageRegulation().getRegulatingTerminal().getConnectableId());
        assertNull(twtResult.get().getAttributes().getLeg1().getRatioTapChangerAttributes().getVoltageRegulation().getRegulatingTerminal().getSide());
        assertNull(twtResult.get().getAttributes().getLeg1().getRatioTapChangerAttributes().getVoltageRegulation().getRegulationMode());
        assertNull(twtResult.get().getAttributes().getLeg1().getRatioTapChangerAttributes().getVoltageRegulation().getLocalTerminal());
        // phase tap changer side 1
        assertEquals(loadId, twtResult.get().getAttributes().getLeg1().getPhaseTapChangerAttributes().getRegulatingPoint().getRegulatingTerminal().getConnectableId());
        assertNull(twtResult.get().getAttributes().getLeg1().getPhaseTapChangerAttributes().getRegulatingPoint().getRegulatingTerminal().getSide());
        assertNull(twtResult.get().getAttributes().getLeg1().getPhaseTapChangerAttributes().getRegulatingPoint().getRegulationMode());
        assertNull(twtResult.get().getAttributes().getLeg1().getPhaseTapChangerAttributes().getRegulatingPoint().getLocalTerminal());

        // phase tap changer side 2
        assertEquals(loadId, twtResult.get().getAttributes().getLeg2().getPhaseTapChangerAttributes().getRegulatingPoint().getRegulatingTerminal().getConnectableId());
        assertNull(twtResult.get().getAttributes().getLeg2().getPhaseTapChangerAttributes().getRegulatingPoint().getRegulatingTerminal().getSide());
        assertNull(twtResult.get().getAttributes().getLeg2().getPhaseTapChangerAttributes().getRegulatingPoint().getRegulationMode());
        assertNull(twtResult.get().getAttributes().getLeg2().getPhaseTapChangerAttributes().getRegulatingPoint().getLocalTerminal());

        assertTrue(twtResult.get().getAttributes().getRegulatingEquipments().isEmpty());

        Optional<Resource<LoadAttributes>> loadResult = networkStoreRepository.getLoad(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, loadId);
        assertTrue(loadResult.isPresent());
        assertEquals(3, loadResult.get().getAttributes().getRegulatingEquipments().size());
        assertTrue(loadResult.get().getAttributes().getRegulatingEquipments().contains(new RegulatingEquipmentIdentifier(twtId,
            ResourceType.THREE_WINDINGS_TRANSFORMER, RegulatingTapChangerType.PHASE_TAP_CHANGER_SIDE_ONE)));
        assertTrue(loadResult.get().getAttributes().getRegulatingEquipments().contains(new RegulatingEquipmentIdentifier(twtId,
            ResourceType.THREE_WINDINGS_TRANSFORMER, RegulatingTapChangerType.RATIO_TAP_CHANGER_SIDE_ONE)));
        assertTrue(loadResult.get().getAttributes().getRegulatingEquipments().contains(new RegulatingEquipmentIdentifier(twtId,
            ResourceType.THREE_WINDINGS_TRANSFORMER, RegulatingTapChangerType.PHASE_TAP_CHANGER_SIDE_TWO)));

        // delete
        networkStoreRepository.deleteThreeWindingsTransformers(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, Collections.singletonList(twtId));
        networkStoreRepository.deleteLoads(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, Collections.singletonList(loadId));
        assertTrue(networkStoreRepository.getLoad(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, loadId).isEmpty());
        assertTrue(networkStoreRepository.getThreeWindingsTransformer(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, twtId).isEmpty());
    }

    @Test
    void testBindAttributesForBranch() {
        BranchSvAttributes attributes = BranchSvAttributes.builder()
                .p1(100.0)
                .q1(50.0)
                .p2(-100.0)
                .q2(-50.0)
                .build();
        List<Object> values = new ArrayList<>();
        NetworkStoreRepository.bindBranchSvAttributes(attributes, values);

        assertEquals(4, values.size());
        assertEquals(100.0, values.get(0));
        assertEquals(50.0, values.get(1));
        assertEquals(-100.0, values.get(2));
        assertEquals(-50.0, values.get(3));
    }

    @Test
    void testUpdateAttributesForBranch() {
        BranchAttributes existingAttributes = LineAttributes.builder()
                .p1(0.0)
                .q1(0.0)
                .p2(0.0)
                .q2(0.0)
                .build();
        BranchSvAttributes newAttributes = BranchSvAttributes.builder()
                .p1(120.0)
                .q1(60.0)
                .p2(-120.0)
                .q2(-60.0)
                .build();

        NetworkStoreRepository.updateBranchSvAttributes(existingAttributes, newAttributes);

        assertEquals(120.0, existingAttributes.getP1(), 0.1);
        assertEquals(60.0, existingAttributes.getQ1(), 0.1);
        assertEquals(-120.0, existingAttributes.getP2(), 0.1);
        assertEquals(-60.0, existingAttributes.getQ2(), 0.1);
    }

    @Test
    void testBindAttributesForInjection() {
        InjectionSvAttributes attributes = InjectionSvAttributes.builder()
                .p(150.0)
                .q(75.0)
                .build();
        List<Object> values = new ArrayList<>();
        NetworkStoreRepository.bindInjectionSvAttributes(attributes, values);

        assertEquals(2, values.size());
        assertEquals(150.0, values.get(0));
        assertEquals(75.0, values.get(1));
    }

    @Test
    void testUpdateAttributesForInjection() {
        InjectionAttributes existingAttributes = LoadAttributes.builder()
                .p(0.0)
                .q(0.0)
                .build();
        InjectionSvAttributes newAttributes = InjectionSvAttributes.builder()
                .p(180.0)
                .q(90.0)
                .build();

        NetworkStoreRepository.updateInjectionSvAttributes(existingAttributes, newAttributes);

        assertEquals(180.0, existingAttributes.getP(), 0.1);
        assertEquals(90.0, existingAttributes.getQ(), 0.1);
    }

    @Test
    void testBindAttributesForThreeWindingsTransformer() {
        ThreeWindingsTransformerSvAttributes attributes = ThreeWindingsTransformerSvAttributes.builder()
                .p1(10.0)
                .p2(20.0)
                .p3(30.0)
                .q1(5.0)
                .q2(10.0)
                .q3(15.0)
                .leg1(LegSvAttributes.builder().ratioTapChangerAttributes(TapChangerSvAttributes.builder().solvedTapPosition(2).build()).build())
                .build();
        List<Object> values = new ArrayList<>();
        NetworkStoreRepository.bindThreeWindingsTransformerSvAttributes(attributes, values);

        assertEquals(12, values.size());
        assertEquals(10.0, values.get(0));
        assertEquals(5.0, values.get(1));
        assertEquals(20.0, values.get(2));
        assertEquals(10.0, values.get(3));
        assertEquals(30.0, values.get(4));
        assertEquals(15.0, values.get(5));
        assertEquals(2, values.get(6));
        assertNull(values.get(7));
        assertNull(values.get(8));
        assertNull(values.get(9));
        assertNull(values.get(10));
        assertNull(values.get(11));
    }

    @Test
    void testUpdateAttributesForThreeWindingsTransformer() {
        ThreeWindingsTransformerAttributes existingAttributes = ThreeWindingsTransformerAttributes.builder()
                .p1(0.0)
                .p2(0.0)
                .p3(0.0)
                .q1(0.0)
                .q2(0.0)
                .q3(0.0)
                .build();
        ThreeWindingsTransformerSvAttributes newAttributes = ThreeWindingsTransformerSvAttributes.builder()
                .p1(10.0)
                .p2(20.0)
                .p3(30.0)
                .q1(5.0)
                .q2(10.0)
                .q3(15.0)
                .build();

        NetworkStoreRepository.updateThreeWindingsTransformerSvAttributes(existingAttributes, newAttributes);

        assertEquals(10.0, existingAttributes.getP1(), 0.1);
        assertEquals(5.0, existingAttributes.getQ1(), 0.1);
        assertEquals(20.0, existingAttributes.getP2(), 0.1);
        assertEquals(10.0, existingAttributes.getQ2(), 0.1);
        assertEquals(30.0, existingAttributes.getP3(), 0.1);
        assertEquals(15.0, existingAttributes.getQ3(), 0.1);
    }

    @Test
    void testBindAttributesForVoltageLevel() {
        List<CalculatedBusAttributes> calculatedBusAttributesBv =
                List.of(CalculatedBusAttributes.builder().v(8.0).angle(6.9).build(), CalculatedBusAttributes.builder().v(9.0).angle(7.9).build());
        List<CalculatedBusAttributes> calculatedBusAttributesForBusBv =
                List.of(CalculatedBusAttributes.builder().v(2.0).angle(180).build(), CalculatedBusAttributes.builder().v(1.0).angle(90).build());
        Map<Integer, Integer> nodeToCalculatedBusForBusView = Map.of(1, 1, 2, 4);
        VoltageLevelSvAttributes attributes = VoltageLevelSvAttributes.builder()
                .calculatedBusesForBusView(calculatedBusAttributesBv)
                .nodeToCalculatedBusForBusView(nodeToCalculatedBusForBusView)
                .calculatedBusesForBusBreakerView(calculatedBusAttributesForBusBv)
                .build();
        List<Object> values = new ArrayList<>();
        NetworkStoreRepository.bindVoltageLevelSvAttributes(attributes, values);

        assertEquals(3, values.size());
        assertEquals(calculatedBusAttributesBv, values.get(0));
        assertEquals(calculatedBusAttributesForBusBv, values.get(1));
        assertEquals(nodeToCalculatedBusForBusView, values.get(2));
    }

    @Test
    void testUpdateAttributesForVoltageLevel() {
        List<CalculatedBusAttributes> calculatedBusAttributesBv = List.of(CalculatedBusAttributes.builder().v(8.0).angle(6.9).build(), CalculatedBusAttributes.builder().v(9.0).angle(7.9).build());
        Map<Integer, Integer> nodeToCalculatedBusForBusView = Map.of(1, 1, 2, 4);
        List<CalculatedBusAttributes> calculatedBusAttributesBbv = List.of(CalculatedBusAttributes.builder().v(10.0).angle(3.9).build(), CalculatedBusAttributes.builder().v(6.0).angle(1.9).build());
        VoltageLevelAttributes existingAttributes = VoltageLevelAttributes.builder()
                .calculatedBusesForBusView(new ArrayList<>())
                .nodeToCalculatedBusForBusBreakerView(new HashMap<>())
                .calculatedBusesForBusBreakerView(new ArrayList<>())
                .build();
        VoltageLevelSvAttributes newAttributes = VoltageLevelSvAttributes.builder()
                .calculatedBusesForBusView(calculatedBusAttributesBv)
                .nodeToCalculatedBusForBusView(nodeToCalculatedBusForBusView)
                .calculatedBusesForBusBreakerView(calculatedBusAttributesBbv)
                .build();

        NetworkStoreRepository.updateVoltageLevelSvAttributes(existingAttributes, newAttributes);

        assertEquals(calculatedBusAttributesBv, existingAttributes.getCalculatedBusesForBusView());
        assertEquals(nodeToCalculatedBusForBusView, existingAttributes.getNodeToCalculatedBusForBusView());
        assertEquals(calculatedBusAttributesBbv, existingAttributes.getCalculatedBusesForBusBreakerView());
    }

    @Test
    void testTwtMappings() {
        NetworkAttributes networkAttributes = new NetworkAttributes();
        networkAttributes.setUuid(NETWORK_UUID);
        networkStoreRepository.createNetworks(List.of(Resource.networkBuilder().attributes(networkAttributes).id("testId1").build()));
        String twtId = "twt1";
        Resource<TwoWindingsTransformerAttributes> twt = Resource.twoWindingsTransformerBuilder()
            .id(twtId)
            .attributes(TwoWindingsTransformerAttributes.builder()
                .voltageLevelId1("vl1")
                .voltageLevelId2("vl2")
                .name(twtId)
                .ratioTapChangerAttributes(RatioTapChangerAttributes.builder()
                    .solvedTapPosition(1)
                    .build())
                .phaseTapChangerAttributes(PhaseTapChangerAttributes.builder()
                    .solvedTapPosition(2)
                    .loadTapChangingCapabilities(true)
                    .build())
                .build())
            .build();
        networkStoreRepository.createTwoWindingsTransformers(NETWORK_UUID, List.of(twt));

        Optional<Resource<TwoWindingsTransformerAttributes>> retrievedTwt = networkStoreRepository.getTwoWindingsTransformer(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, twtId);
        assertTrue(retrievedTwt.isPresent());
        assertNotNull(retrievedTwt.get().getAttributes().getRatioTapChangerAttributes());
        assertEquals(1, retrievedTwt.get().getAttributes().getRatioTapChangerAttributes().getSolvedTapPosition());
        assertNotNull(retrievedTwt.get().getAttributes().getPhaseTapChangerAttributes());
        assertTrue(retrievedTwt.get().getAttributes().getPhaseTapChangerAttributes().isLoadTapChangingCapabilities());
        assertEquals(2, retrievedTwt.get().getAttributes().getPhaseTapChangerAttributes().getSolvedTapPosition());
    }

    @Test
    void test3wtMappings() {
        NetworkAttributes networkAttributes = new NetworkAttributes();
        networkAttributes.setUuid(NETWORK_UUID);
        networkStoreRepository.createNetworks(List.of(Resource.networkBuilder().attributes(networkAttributes).id("testId1").build()));
        String twtId = "twt1";
        Resource<ThreeWindingsTransformerAttributes> twt = Resource.threeWindingsTransformerBuilder()
            .id(twtId)
            .attributes(ThreeWindingsTransformerAttributes.builder()
                .name(twtId)
                .leg1(LegAttributes.builder()
                    .voltageLevelId("vl1")
                    .ratioTapChangerAttributes(RatioTapChangerAttributes.builder()
                        .solvedTapPosition(1)
                        .build())
                    .phaseTapChangerAttributes(PhaseTapChangerAttributes.builder()
                        .solvedTapPosition(2)
                        .loadTapChangingCapabilities(true)
                        .build())
                    .build())
                .leg2(LegAttributes.builder()
                    .voltageLevelId("vl2").build())
                .leg3(LegAttributes.builder()
                    .voltageLevelId("vl3").build())
                .build())
            .build();
        networkStoreRepository.createThreeWindingsTransformers(NETWORK_UUID, List.of(twt));

        Optional<Resource<ThreeWindingsTransformerAttributes>> retrievedTwt = networkStoreRepository.getThreeWindingsTransformer(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, twtId);
        assertTrue(retrievedTwt.isPresent());
        assertNotNull(retrievedTwt.get().getAttributes().getLeg1().getRatioTapChangerAttributes());
        assertEquals(1, retrievedTwt.get().getAttributes().getLeg1().getRatioTapChangerAttributes().getSolvedTapPosition());
        assertNotNull(retrievedTwt.get().getAttributes().getLeg1().getPhaseTapChangerAttributes());
        assertTrue(retrievedTwt.get().getAttributes().getLeg1().getPhaseTapChangerAttributes().isLoadTapChangingCapabilities());
        assertEquals(2, retrievedTwt.get().getAttributes().getLeg1().getPhaseTapChangerAttributes().getSolvedTapPosition());
    }

    @Test
    void testLineWithoutSelectedOlgShouldNotThrow() {
        NetworkAttributes networkAttributes = new NetworkAttributes();
        networkAttributes.setUuid(NETWORK_UUID);
        networkStoreRepository.createNetworks(List.of(Resource.networkBuilder().attributes(networkAttributes).id("testId1").build()));

        String lineId = "line1";
        Resource<LineAttributes> line1 = Resource.lineBuilder()
                .id(lineId)
                .attributes(LineAttributes.builder()
                        .voltageLevelId1("vl1")
                        .voltageLevelId2("vl2")
                        .build())
                .build();
        networkStoreRepository.createLines(NETWORK_UUID, List.of(line1));

        assertNotNull(networkStoreRepository.getLine(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, lineId));
        assertTrue(networkStoreRepository.getAllSelectedOperationalLimitsGroupAttributesByResourceType(NETWORK_UUID, Resource.INITIAL_VARIANT_NUM, ResourceType.LINE).isEmpty());
    }

    @Test
    void testBindAttributesForShuntCompensatorSv() {
        ShuntCompensatorSvAttributes attributes = ShuntCompensatorSvAttributes.builder()
                .p(3)
                .q(2)
                .solvedSectionCount(1)
                .build();
        List<Object> values = new ArrayList<>();
        NetworkStoreRepository.bindShuntCompensatorSvAttributes(attributes, values);

        assertEquals(3, values.size());
        assertEquals(3.0, values.get(0));
        assertEquals(2.0, values.get(1));
        assertEquals(1, values.get(2));
    }

    @Test
    void testUpdateAttributesForShuntCompensatorSv() {
        ShuntCompensatorAttributes existingAttributes = ShuntCompensatorAttributes.builder()
                .build();
        ShuntCompensatorSvAttributes newAttributes = ShuntCompensatorSvAttributes.builder()
                .p(3)
                .q(2)
                .solvedSectionCount(1)
                .build();

        NetworkStoreRepository.updateShuntCompensatorSvAttributes(existingAttributes, newAttributes);

        assertEquals(3.0, existingAttributes.getP());
        assertEquals(2.0, existingAttributes.getQ());
        assertEquals(1, existingAttributes.getSolvedSectionCount());
    }

    @Test
    void testUpdateAttributesForThreeWindingsTransformerSvTapChangers() {
        ThreeWindingsTransformerAttributes existingAttributes = ThreeWindingsTransformerAttributes.builder()
                .leg1(LegAttributes.builder()
                        .phaseTapChangerAttributes(PhaseTapChangerAttributes.builder().build())
                        .ratioTapChangerAttributes(RatioTapChangerAttributes.builder().build())
                        .build())
                .leg2(LegAttributes.builder()
                        .phaseTapChangerAttributes(PhaseTapChangerAttributes.builder().build())
                        .ratioTapChangerAttributes(RatioTapChangerAttributes.builder().build())
                        .build())
                .leg3(LegAttributes.builder()
                        .phaseTapChangerAttributes(PhaseTapChangerAttributes.builder().build())
                        .ratioTapChangerAttributes(RatioTapChangerAttributes.builder().build())
                        .build())
                .build();
        ThreeWindingsTransformerSvAttributes newAttributes = ThreeWindingsTransformerSvAttributes.builder()
                .p1(1)
                .q1(2)
                .p2(3)
                .q2(4)
                .p3(5)
                .q3(6)
                .leg1(LegSvAttributes.builder()
                        .phaseTapChangerAttributes(TapChangerSvAttributes.builder()
                                .solvedTapPosition(7)
                                .build())
                        .ratioTapChangerAttributes(TapChangerSvAttributes.builder()
                                .solvedTapPosition(8)
                                .build())
                        .build())
                .leg2(LegSvAttributes.builder()
                        .phaseTapChangerAttributes(TapChangerSvAttributes.builder()
                                .solvedTapPosition(9)
                                .build())
                        .ratioTapChangerAttributes(TapChangerSvAttributes.builder()
                                .solvedTapPosition(10)
                                .build())
                        .build())
                .leg3(LegSvAttributes.builder()
                        .phaseTapChangerAttributes(TapChangerSvAttributes.builder()
                                .solvedTapPosition(11)
                                .build())
                        .ratioTapChangerAttributes(TapChangerSvAttributes.builder()
                                .solvedTapPosition(12)
                                .build())
                        .build())
                .build();

        NetworkStoreRepository.updateThreeWindingsTransformerSvAttributes(existingAttributes, newAttributes);

        assertEquals(1.0, existingAttributes.getP1());
        assertEquals(2.0, existingAttributes.getQ1());
        assertEquals(3.0, existingAttributes.getP2());
        assertEquals(4.0, existingAttributes.getQ2());
        assertEquals(5.0, existingAttributes.getP3());
        assertEquals(6.0, existingAttributes.getQ3());
        assertEquals(7, existingAttributes.getLeg1().getPhaseTapChangerAttributes().getSolvedTapPosition());
        assertEquals(8, existingAttributes.getLeg1().getRatioTapChangerAttributes().getSolvedTapPosition());
        assertEquals(9, existingAttributes.getLeg2().getPhaseTapChangerAttributes().getSolvedTapPosition());
        assertEquals(10, existingAttributes.getLeg2().getRatioTapChangerAttributes().getSolvedTapPosition());
        assertEquals(11, existingAttributes.getLeg3().getPhaseTapChangerAttributes().getSolvedTapPosition());
        assertEquals(12, existingAttributes.getLeg3().getRatioTapChangerAttributes().getSolvedTapPosition());
    }
}
