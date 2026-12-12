package com.example.ui.navigation

object Routes {
    const val WELCOME = "welcome"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val ADMIN_LOGIN = "admin_login"
    const val ADMIN_HOME = "admin_home"
    const val PENDING_APPROVAL = "pending_approval"
    const val ACCOUNT_STATUS = "account_status"
    const val ACCOUNT_STATUS_WITH_ARG = "account_status/{mode}"

    const val STUDENT_HOME = "student_home"
    const val MY_CLASSES = "my_classes"
    const val WEEKLY_SCHEDULE = "weekly_schedule"
    const val MESSAGES = "messages"
    const val STUDENT_PROFILE = "student_profile"

    const val ONLINE_CLASSROOM = "online_classroom"
    const val ASSIGNMENTS = "assignments"
    const val EXAMS = "exams"
    const val GRADES_PROGRESS = "grades_progress"
    const val ATTENDANCE = "attendance"
    const val DIGITAL_LIBRARY = "digital_library"
    const val ANNOUNCEMENTS = "announcements"
    const val SUPPORT_CENTER = "support_center"
    const val CERTIFICATES = "certificates"

    fun accountStatus(mode: String): String = "$ACCOUNT_STATUS/$mode"
}
