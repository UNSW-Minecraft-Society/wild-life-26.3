package mcsoc.wildlife.permissions

import java.util.function.Predicate

import net.minecraft.commands.CommandSourceStack
import net.minecraft.resources.Identifier
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.permissions.PermissionLevel
import net.minecraft.world.entity.Entity

import net.fabricmc.fabric.api.permission.v1.PermissionContextOwner
import net.fabricmc.fabric.api.permission.v1.PermissionNode
import net.fabricmc.fabric.api.permission.v1.PermissionPredicates


private const val ROOT_NODE = "wildlife"
private const val EVENTRUNNER_PERMISSION_NODE = "operator"
private const val ADMIN_PERMISSION_NODE = "admin"

// Mojang HATES fun and BANS (R) -> V 
private fun <T : PermissionContextOwner> checkPermissionFor(node: String, fallback: PermissionLevel? = null): Predicate<T> = 
    PermissionPredicates.require<T>(
        PermissionNode.of(ROOT_NODE, EVENTRUNNER_PERMISSION_NODE),
        fallback ?: PermissionLevel.ADMINS
    )

val checkPlayerRunnerPerms = checkPermissionFor<ServerPlayer>(EVENTRUNNER_PERMISSION_NODE)
val checkSourceRunnerPerms = checkPermissionFor<CommandSourceStack>(EVENTRUNNER_PERMISSION_NODE)

val checkPlayerAdminPerms = checkPermissionFor<ServerPlayer>(ADMIN_PERMISSION_NODE)
val checkSourceAdminPerms = checkPermissionFor<CommandSourceStack>(ADMIN_PERMISSION_NODE)
