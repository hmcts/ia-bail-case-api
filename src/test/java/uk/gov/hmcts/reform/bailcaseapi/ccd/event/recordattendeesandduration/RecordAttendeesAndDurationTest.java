package uk.gov.hmcts.reform.bailcaseapi.ccd.event.recordattendeesandduration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.RETURNS_SELF;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockingDetails;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import uk.gov.hmcts.ccd.sdk.api.ConfigBuilder;
import uk.gov.hmcts.ccd.sdk.api.Event;
import uk.gov.hmcts.ccd.sdk.api.EventTypeBuilder;
import uk.gov.hmcts.ccd.sdk.api.FieldCollection;
import uk.gov.hmcts.ccd.sdk.api.Permission;
import uk.gov.hmcts.reform.bailcaseapi.ccd.model.CaseData;
import uk.gov.hmcts.reform.bailcaseapi.ccd.model.State;
import uk.gov.hmcts.reform.bailcaseapi.ccd.model.UserRole;

@SuppressWarnings("unchecked")
class RecordAttendeesAndDurationTest {

    private static final String BAIL_URL = "${CCD_DEF_BAIL_URL}/bail/";

    private final ConfigBuilder<CaseData, State, UserRole> builder = mock(ConfigBuilder.class);
    private final EventTypeBuilder<CaseData, UserRole, State> eventTypeBuilder = mock(EventTypeBuilder.class);
    private final Event.EventBuilder<CaseData, UserRole, State> eventBuilder =
        mock(Event.EventBuilder.class, RETURNS_SELF);
    private final FieldCollection.FieldCollectionBuilder<CaseData, State, Event.EventBuilder<CaseData, UserRole, State>>
        fields = mock(FieldCollection.FieldCollectionBuilder.class, RETURNS_DEEP_STUBS);

    @BeforeEach
    void setUp() {
        when(builder.event("recordAttendeesAndDuration")).thenReturn(eventTypeBuilder);
        when(eventTypeBuilder.forStates(any(State[].class))).thenReturn(eventBuilder);
        when(eventBuilder.fields()).thenReturn(fields);

        new RecordAttendeesAndDuration().configure(builder);
    }

    @Test
    void should_be_available_from_submission_until_the_application_has_ended() {
        verify(eventTypeBuilder).forStates(
            State.applicationSubmitted,
            State.bailSummaryUploaded,
            State.unsignedDecision,
            State.decisionConditionalBail,
            State.decisionDecided,
            State.applicationEnded
        );
        verify(eventTypeBuilder, never()).forStateTransition(any(State.class), any(State.class));
    }

    @Test
    void should_be_granted_to_the_admin_officer_only() {
        verify(eventBuilder).explicitGrants();
        verify(eventBuilder).grant(Permission.CRUD, UserRole.CASEWORKER_IA_ADMOFFICER);
        long grants = mockingDetails(eventBuilder).getInvocations().stream()
            .filter(invocation -> invocation.getMethod().getName().startsWith("grant"))
            .count();
        assertEquals(1, grants);
    }

    @Test
    void should_set_the_name_and_the_callbacks() {
        verify(eventBuilder).name("Record attendees and duration");
        verify(eventBuilder).endButtonLabel("Record attendees and duration");
        verify(eventBuilder).showSummary();
        verify(eventBuilder).aboutToStartCallback(BAIL_URL + "ccdAboutToStart", 5, 5, 5, 5);
        verify(eventBuilder).aboutToSubmitCallback(BAIL_URL + "ccdAboutToSubmit", 5, 5, 5, 5);
    }

    @Test
    void should_add_the_pages_in_order() {
        InOrder inOrder = inOrder(fields);
        inOrder.verify(fields).page(
            "selectHearingRecordAttendeesAndDuration",
            BAIL_URL + "ccdMidEvent?pageId=selectHearingRecordAttendeesAndDuration", 5, 5, 5, 5);
        inOrder.verify(fields).page("hearingDataRecordAttendeesAndDuration");
        inOrder.verify(fields).page("hearingStageRecordAttendeesAndDuration");
        inOrder.verify(fields).page("dateOfHearingRecordAttendeesAndDuration");
        inOrder.verify(fields).page("hearingDayRequiredRecordAttendeesAndDuration");
        inOrder.verify(fields).page(
            "timesRecordAttendeesAndDuration",
            BAIL_URL + "ccdMidEvent?pageId=timesRecordAttendeesAndDuration", 5, 5, 5, 5);
        inOrder.verify(fields).page("participantsRecordAttendeesAndDuration");
    }
}
