package uk.gov.hmcts.reform.bailcaseapi.ccd.event.recordattendeesandduration;

import org.springframework.stereotype.Component;
import uk.gov.hmcts.ccd.sdk.api.CCDConfig;
import uk.gov.hmcts.ccd.sdk.api.ConfigBuilder;
import uk.gov.hmcts.ccd.sdk.api.Permission;
import uk.gov.hmcts.reform.bailcaseapi.ccd.model.CaseData;
import uk.gov.hmcts.reform.bailcaseapi.ccd.model.State;
import uk.gov.hmcts.reform.bailcaseapi.ccd.model.UserRole;

/**
 * Event {@code recordAttendeesAndDuration} for case type {@code Bail}.
 */
@Component
public class RecordAttendeesAndDuration implements CCDConfig<CaseData, State, UserRole> {
    /**
     * The CCD event ID.
     */
    public static final String RECORD_ATTENDEES_AND_DURATION = "recordAttendeesAndDuration";

    /**
     * Registers event {@code recordAttendeesAndDuration}.
     *
     * @param builder the config builder
     */
    @Override
    public void configure(ConfigBuilder<CaseData, State, UserRole> builder) {
        var fields = builder.event(RECORD_ATTENDEES_AND_DURATION)
            .forStates(
                State.applicationSubmitted,
                State.bailSummaryUploaded,
                State.unsignedDecision,
                State.decisionConditionalBail,
                State.decisionDecided,
                State.applicationEnded
            )
            .name("Record attendees and duration")
            .description("Record attendees and duration event")
            .displayOrder(31)
            .showSummary()
            .endButtonLabel("Record attendees and duration")
            .aboutToStartCallback("${CCD_DEF_BAIL_URL}/bail/ccdAboutToStart", 5, 5, 5, 5)
            .aboutToSubmitCallback("${CCD_DEF_BAIL_URL}/bail/ccdAboutToSubmit", 5, 5, 5, 5)
            .explicitGrants()
            .grant(Permission.CRUD, UserRole.CASEWORKER_IA_ADMOFFICER)
            .fields();
        SelectHearingRecordAttendeesAndDurationPage.apply(fields);
        HearingDataRecordAttendeesAndDurationPage.apply(fields);
        HearingStageRecordAttendeesAndDurationPage.apply(fields);
        DateOfHearingRecordAttendeesAndDurationPage.apply(fields);
        HearingDayRequiredRecordAttendeesAndDurationPage.apply(fields);
        TimesRecordAttendeesAndDurationPage.apply(fields);
        ParticipantsRecordAttendeesAndDurationPage.apply(fields);
    }
}
