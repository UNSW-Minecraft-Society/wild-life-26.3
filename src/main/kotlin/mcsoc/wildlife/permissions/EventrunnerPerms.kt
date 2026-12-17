package mcsoc.wildlife.permissions

import me.lucko.fabric.api.permissions.v0.Permissions
import net.minecraft.commands.CommandSourceStack
import net.minecraft.resources.Identifier
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.permissions.PermissionLevel

private const val ROOT_NODE = "wildlife"
private const val EVENTRUNNER_PERMISSION_NODE = "$ROOT_NODE.operator"
private const val ADMIN_PERMISSION_NODE = "$ROOT_NODE.admin"

private fun checkPlayerFor(node: String, fallback: PermissionLevel? = null): (ServerPlayer) -> Boolean = {
    Permissions.check(it, node, fallback ?: PermissionLevel.ADMINS)
}
private fun checkSourceFor(node: String, fallback: PermissionLevel? = null): (CommandSourceStack) -> Boolean = {
    Permissions.check(it, node, fallback ?: PermissionLevel.ADMINS)
}

val checkPlayerRunnerPerms = checkPlayerFor(EVENTRUNNER_PERMISSION_NODE)
val checkSourceRunnerPerms = checkSourceFor(EVENTRUNNER_PERMISSION_NODE)

val checkPlayerAdminPerms = checkPlayerFor(ADMIN_PERMISSION_NODE, PermissionLevel.ADMINS)
val checkSourceAdminPerms = checkSourceFor(ADMIN_PERMISSION_NODE, PermissionLevel.ADMINS)