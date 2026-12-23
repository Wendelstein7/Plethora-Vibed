package io.sc3.plethora.api.method

import net.minecraft.world.phys.Vec3
import io.sc3.plethora.util.Vec2d

fun Vec2d?.toResult(): FutureMethodResult =
  this?.let { FutureMethodResult.result(it.x, it.y) } ?: FutureMethodResult.empty()

fun Vec3?.toResult(): FutureMethodResult =
  this?.let { FutureMethodResult.result(it.x, it.y, it.z) } ?: FutureMethodResult.empty()
