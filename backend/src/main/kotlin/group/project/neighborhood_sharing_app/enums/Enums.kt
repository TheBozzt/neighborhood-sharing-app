package group.project.neighborhood_sharing_app.enums

enum class AccountStatus { PENDING, ACTIVE, DELETED }
enum class UserRole { GUEST, RESIDENT, MODERATOR }

enum class RentalStatus {
    PENDING, ACCEPTED, REJECTED, CANCELLED, HANDED_OVER, COMPLETED;}

enum class ExchangeStage { HANDOVER, RETURN }

enum class ReportReason { DAMAGE, NOT_RETURNED, BEHAVIOUR }

enum class ReportDecision { VALID, INVALID }