package in.sachetsaarthi.alerts.adapter;

import in.sachetsaarthi.alerts.domain.Alert;
import in.sachetsaarthi.alerts.domain.AlertSourceType;

/**
 * Stable abstraction for all alert sources.
 *
 * <p>Every alert source — manual, CAP XML, and future official sources — implements this
 * interface and produces the same normalized {@link Alert} representation. Business logic
 * depends on this abstraction, never on a concrete adapter (Rule 3 / Rule 4).</p>
 *
 * <p>Future adapters ({@code OfficialCdotAdapter}, {@code AuthorizedApiAdapter}) are
 * intentionally NOT implemented here — do not invent official integration specifications.
 * See docs/alerts/CDOT_FUTURE_INTEGRATION.md.</p>
 */
public interface AlertAdapter {

    /** Whether this adapter handles the given source type. */
    boolean supports(AlertSourceType sourceType);

    /** The source type this adapter produces. */
    AlertSourceType sourceType();

    /** Stable adapter code used for source traceability. */
    String sourceCode();
}
