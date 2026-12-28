package wendelstein7.plethora.gameplay.modules.laser

import com.mojang.authlib.GameProfile
import wendelstein7.plethora.Plethora
import wendelstein7.plethora.Plethora.config
import wendelstein7.plethora.api.IPlayerOwnable
import wendelstein7.plethora.gameplay.PlethoraBlockTags.LASER_DONT_DROP
import wendelstein7.plethora.gameplay.PlethoraEntityTags
import wendelstein7.plethora.gameplay.PlethoraFakePlayer
import wendelstein7.plethora.gameplay.registry.Registration
import wendelstein7.plethora.gameplay.registry.Registration.ModDamageSources
import wendelstein7.plethora.util.PlayerHelpers
import wendelstein7.plethora.util.WorldPosition
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.DoublePlantBlock
import net.minecraft.world.level.block.Portal
import net.minecraft.world.level.block.TntBlock
import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.LiquidBlock
import net.minecraft.world.level.block.GameMasterBlock
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundSource
import net.minecraft.sounds.SoundEvents.FLINTANDSTEEL_USE
import net.minecraft.resources.Identifier
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult
import net.minecraft.core.BlockPos
import net.minecraft.world.level.ChunkPos
import net.minecraft.util.Mth
import net.minecraft.world.phys.Vec3
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import java.lang.Math.PI
import java.util.*
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class LaserEntity : Entity, IPlayerOwnable {
  private var shooter: Entity? = null
  private var shooterPlayer: Player? = null
  private var shooterOwner: GameProfile? = null

  private var shooterPos: WorldPosition? = null

  /**
   * Whether this was fired by a player who can't break blocks. A fake player takes their place once the laser is loaded
   * again, such as after going through a portal, so we have to remember this.
   */
  private var shooterRestricted = false

  var potency = 0.0f
  var spawnTime = level().gameTime

  constructor(entityType: EntityType<LaserEntity>, world: Level) : super(entityType, world)

  constructor(world: Level, shooter: Entity,
              inaccuracy: Float, potency: Float) : super(Registration.LASER_ENTITY, world) {
    this.potency = potency
    setShooter(shooter, PlayerHelpers.getProfile(shooter))

    val yaw = shooter.yRot.toDouble()
    val pitch = shooter.xRot

    val pos = shooter.eyePosition
    setPos(pos.subtract(
      cos(yaw / 180.0 * PI) * 0.16,
      0.1,
      sin(yaw / 180.0 * PI) * 0.16
    ))

    val vel = Vec3(
      -sin(yaw / 180.0 * PI) * cos(pitch / 180.0 * PI),
      -sin(pitch / 180.0 * PI),
      cos(yaw / 180.0 * PI) * cos(pitch / 180.0 * PI)
    ).also { deltaMovement = it }

    shoot(vel.x, vel.y, vel.z, 1.5f, inaccuracy)
  }

  constructor(world: Level, shooterPos: Vec3) : this(Registration.LASER_ENTITY, world) {
    this.shooterPos = WorldPosition(world, shooterPos)
  }

  fun setShooter(shooter: Entity?, profile: GameProfile?) {
    this.shooter = shooter
    shooterOwner = profile
    shooterRestricted = shooter is ServerPlayer && shooter.gameMode.gameModeForPlayer.isBlockPlacingRestricted
  }

  override fun defineSynchedData(builder: SynchedEntityData.Builder) {}

  fun shoot(vx: Double, vy: Double, vz: Double, velocity: Float, inaccuracy: Float) {
    val vec3d = Vec3(vx, vy, vz)
      .normalize()
      .add(
        random.nextGaussian() * 0.0075 * inaccuracy.toDouble(),
        random.nextGaussian() * 0.0075 * inaccuracy.toDouble(),
        random.nextGaussian() * 0.0075 * inaccuracy.toDouble()
      )
      .scale(velocity.toDouble())

    setDeltaMovement(vec3d)
    yRot = (Mth.atan2(vec3d.x, vec3d.z) * 180 / PI).toFloat()
    xRot = (Mth.atan2(vec3d.y, vec3d.horizontalDistance()) * 180 / PI).toFloat()
    yRotO = yRot
    xRotO = xRot
  }

  override fun lerpMotion(movement: Vec3) {
    super.lerpMotion(movement)
    if (xRotO == 0.0f && yRotO == 0.0f) {
      xRot = (Mth.atan2(movement.y, movement.horizontalDistance()) * 180 / PI).toFloat()
      yRot = (Mth.atan2(movement.x, movement.z) * 180 / PI).toFloat()
      xRotO = xRot
      yRotO = yRot
      snapTo(x, y, z, yRot, xRot)
    }
  }

  /** Lasers can't be damaged */
  override fun hurtServer(world: ServerLevel, source: DamageSource, damage: Float) = false

  override fun addAdditionalSaveData(output: ValueOutput) {
    PlayerHelpers.writeProfile(output, shooterOwner)
    output.storeNullable("shooterPos", WorldPosition.CODEC, shooterPos)
    output.putBoolean("shooterRestricted", shooterRestricted)
    output.putFloat("potency", potency)
    output.putLong("spawn", spawnTime)
  }

  override fun readAdditionalSaveData(input: ValueInput) {
    shooter = null
    shooterPlayer = null
    shooterOwner = PlayerHelpers.readProfile(input)
    shooterPos = input.read("shooterPos", WorldPosition.CODEC).orElse(null)

    shooterRestricted = input.getBooleanOr("shooterRestricted", false)
    potency = input.getFloatOr("potency", 0.0f)
    spawnTime = input.getLongOr("spawn", 0L)
  }

  override fun tick() {
    val world = level()
    xo = x
    yo = y
    zo = z

    super.tick()

    if (!world.isClientSide()) {
      var remaining = 1.0
      var ticks = 5 // Maximum of 5 steps. This limit should never be reached, but you never know.

      // Raytrace to the next collision and set our position to there
      while (remaining >= 0.01 && potency > 0 && --ticks >= 0) {
        val pos = position()
        val vel = deltaMovement
        var nextPos = Vec3(
          pos.x + vel.x * remaining,
          pos.y + vel.y * remaining,
          pos.z + vel.z * remaining
        )

        var collision: HitResult? = world.clip(ClipContext(pos, nextPos,
          ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this))
        if (collision != null && collision.type != HitResult.Type.MISS) {
          nextPos = collision.location
        }

        val collisions = world.getEntities(this, boundingBox
          .move(vel.x * remaining, vel.y * remaining, vel.z * remaining)
          .inflate(1.0))
        val shooter = getShooter()

        var closestDistance = nextPos.distanceToSqr(pos)
        var closestEntity: LivingEntity? = null

        for (other in collisions) {
          // TODO: isCollidable is false for everything except boats and shulkers - is there something else
          //       that should be used?
          if (/* other.isCollidable() && */(other != shooter || tickCount >= 5) && other is LivingEntity) {
            if (other is Player && shooter is Player && !shooter.canHarmPlayer(other)) {
              continue
            }

            val size = 0.3f
            val singleCollision = other.getBoundingBox().inflate(size.toDouble())
            val optional = singleCollision.clip(pos, nextPos)

            if (optional.isPresent) {
              val hit = optional.get()
              val distanceSq = hit.distanceToSqr(pos)
              if (distanceSq < closestDistance) {
                closestEntity = other
                closestDistance = distanceSq
                nextPos = hit
              }
            }
          }
        }

        if (closestEntity != null) {
          collision = EntityHitResult(closestEntity)
        }

        remaining -= pos.distanceTo(nextPos) / sqrt(vel.lengthSqr())

        // Set position
        setPos(nextPos)
        // syncPositions(false) // TODO: Verify this is no longer needed

        // Handle collision
        if (collision != null && collision.type != HitResult.Type.MISS) {
          val blockPos = BlockPos.containing(collision.location)
          val portal = world.getBlockState(blockPos).block as? Portal
          if (collision.type == HitResult.Type.BLOCK && portal === Blocks.NETHER_PORTAL) {
            setAsInsidePortal(portal as Portal, blockPos)
          } else {
            onImpact(collision)
          }
        }
      }
    } else {
      // Set position
      val vel = deltaMovement
      val newPos = position().add(vel)
      setPos(newPos)
    }

    if (world is ServerLevel && (potency <= 0 || tickCount > lifetime)) {
      kill(world)
    }
  }

  private fun onImpact(hitResult: HitResult) {
    if (level().isClientSide()) return
    val world = level() as? ServerLevel ?: return

    if (hitResult.type == HitResult.Type.BLOCK) {
      if (hitResult !is BlockHitResult) return

      // Not the block at the hit's location, as some blocks (such as fences) reach into the one above them.
      val position = hitResult.blockPos
      val blockState = world.getBlockState(position)
      val block = blockState.block

      if (!blockState.isAir && blockState.block !is LiquidBlock) {
        val hardness = blockState.getDestroySpeed(world, position)
        val player = getShooterPlayer() ?: return

        // Ensure the player is set up correctly
        syncPositions(true)

        if (!canBreakBlock(world, position, false, player)) {
          potency = -1f
          return
        }

        if (block === Blocks.TNT) {
          if (!askToBreak(world, position, player)) return
          potency -= hardness

          // Ignite TNT blocks
          if (TntBlock.prime(world, position, player, ItemStack.EMPTY)) {
            world.removeBlock(position, false)
          } else {
            potency = -1f // TNT may be disabled, in which case we can't get through
          }
        } else if (block === Blocks.OBSIDIAN) {
          potency -= hardness

          // Attempt to light obsidian blocks, creating a portal
          val offset = position.relative(hitResult.direction)
          val offsetState = world.getBlockState(offset)
          if (!offsetState.isAir) return

          // The obsidian block is checked above, but check the place we're putting the fire too. Mods which protect
          // blocks have to allow both.
          if (canBreakBlock(world, offset, false, player)
            && askToBreak(world, position, player) && askToBreak(world, offset, player)) {
            world.playSound(null, offset, FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0f,
              rand.nextFloat() * 0.4f + 0.8f)
            world.setBlockAndUpdate(offset, Blocks.FIRE.defaultBlockState())
          }
        } else if (hardness > -1 && hardness <= potency) {
          potency -= hardness

          // Mimic the behavior of ServerPlayerInteractionManager.tryBreakBlock. Ask other mods before playerWillDestroy,
          // as that may already drop items.
          if (block !is GameMasterBlock) {
            if (!askToBreak(world, position, player)) return

            // Get the block entity before breaking the block, as we need it in dropStacks before it's removed from the
            // world.
            val blockEntity = world.getBlockEntity(position)

            // Don't do the drops in tryBreakBlock, as onBreak might try to do them itself. For the other cases, call
            // dropStacks after.
            block.playerWillDestroy(world, position, blockState, player)

            val broken = tryBreakBlock(world, position, false, player)
            if (broken) {
              block.destroy(world, position, blockState)
              PlayerBlockBreakEvents.AFTER.invoker().afterBlockBreak(world, player, position, blockState, blockEntity)

              // ServerPlayerInteractionManager only calls dropStacks if the user is not in creative mode. This results
              // in interesting behavior, such as shulker boxes calling dropStacks in onBreak for creative mode, and in
              // getDroppedStacks for survival mode. Since that behavior checks `player`, we need to do it here too.
              // Note that this results in most normal blocks not dropping if a creative player fires a laser. Blocks
              // with special behavior in onBreak (shulkers, computers, chest contents) will still drop.
              // Tall plants are the other way around: they already dropped in playerWillDestroy, unless in creative mode.
              if (!player.isCreative && block !is DoublePlantBlock
                && !BuiltInRegistries.BLOCK.wrapAsHolder(block).`is`(LASER_DONT_DROP)) {
                // ServerPlayerInteractionManager calls dropStacks via afterBreak, but we don't want to increment
                // exhaustion, so call dropStacks directly instead.
                Block.dropResources(blockState, world, position, blockEntity, player, ItemStack.EMPTY)
              }
            }
          }
        } else {
          potency = -1f
        }
      }
    } else if (hitResult.type == HitResult.Type.ENTITY) {
      if (hitResult !is EntityHitResult) return

      val entity: Entity = hitResult.entity
      if (entity is LivingEntity && canDamageEntity(entity)) {
        // Ensure the player is set up correctly
        syncPositions(true)

        val shooter = getShooter()

        if (entity.typeHolder().`is`(PlethoraEntityTags.LASERS_PROVIDE_ENERGY)) {
          // When shooting blazes, apply a strength effect and heal them instead.
          val effect = MobEffectInstance(MobEffects.STRENGTH, (20 * potency).toInt())
          entity.addEffect(effect, shooter)
          entity.heal((potency * config.laser.damage).toFloat())
        } else {
          val source = world.damageSources().source(ModDamageSources.LASER, this, shooter)
          entity.setRemainingFireTicks(5)
          entity.hurtServer(world, source, (potency * config.laser.damage).toFloat())
        }

        potency = -1f
      }
    }
  }

  private fun getShooter(): Entity? {
    if (shooter != null) return shooter

    val world = level() as? ServerLevel ?: return null
    return PlethoraFakePlayer(world, null, shooterOwner)
      .also { shooterPlayer = it; shooter = it }
  }

  private fun getShooterPlayer(): Player? {
    if (shooterPlayer != null) return shooterPlayer

    val shooter = getShooter()
    if (shooter is Player) return shooter.also { shooterPlayer = it }

    val world = level() as? ServerLevel ?: return null
    return PlethoraFakePlayer(world, shooter, shooterOwner)
      .also { shooterPlayer = it }
  }

  private fun syncPositions(force: Boolean) {
    val fakePlayer = shooterPlayer as? PlethoraFakePlayer ?: return
    val shooter = shooter

    if (shooter != null && shooter !== fakePlayer) {
      syncFromEntity(fakePlayer, shooter)
    } else if (shooterPos != null) {
      val current = fakePlayer.level()

      if (current.dimension() != shooterPos!!.worldKey) {
        // Don't load another world unless we have to
        val replace = if (force) shooterPos!!.getWorld(level().server) else shooterPos!!.world

        if (replace == null) {
          syncFromEntity(fakePlayer, this)
        } else {
          syncFromPos(fakePlayer, replace, shooterPos!!.pos, yRot, xRot)
        }
      } else {
        syncFromPos(fakePlayer, current, shooterPos!!.pos, yRot, xRot)
      }
    } else {
      syncFromEntity(fakePlayer, this)
    }
  }

  override fun getOwningProfile(): GameProfile? {
    return shooterOwner
  }

  private fun canBreakBlock(world: Level, pos: BlockPos, drop: Boolean, player: Player): Boolean {
    // Injection point for ClaimKit
    return world.mayInteract(player, pos)
      // Players in adventure mode can't get around that by using a laser
      && !(player is PlethoraFakePlayer && shooterRestricted)
      && !(player is ServerPlayer && player.blockActionRestricted(world, pos, player.gameMode.gameModeForPlayer))
  }

  /**
   * Ask other mods whether a block may be broken, in the same way as for a normal player. This is how most mods protect
   * claimed land. The laser stops if it is not allowed.
   */
  private fun askToBreak(world: Level, pos: BlockPos, player: Player): Boolean {
    val state = world.getBlockState(pos)
    val blockEntity = world.getBlockEntity(pos)
    if (PlayerBlockBreakEvents.BEFORE.invoker().beforeBlockBreak(world, player, pos, state, blockEntity)) return true

    PlayerBlockBreakEvents.CANCELED.invoker().onBlockBreakCanceled(world, player, pos, state, blockEntity)
    potency = -1f
    return false
  }

  private fun tryBreakBlock(world: Level, pos: BlockPos, drop: Boolean, player: Player): Boolean {
    // Injection point for ClaimKit
    return world.destroyBlock(pos, drop, player)
  }

  private fun canDamageEntity(entity: Entity): Boolean {
    // Injection point for ClaimKit
    return true
  }

  companion object {
    private val rand = Random()

    private val lifetime = config.laser.lifetime
    private val trackedLasers = mutableSetOf<LaserEntity>()

    private fun syncFromEntity(player: ServerPlayer, from: Entity) {
      val fromPos = from.position()
      val fromWorld = from.level()

      if (player.level() != fromWorld && fromWorld is ServerLevel) {
        player.setServerLevel(fromWorld)
      }

      player.absSnapTo(fromPos.x, fromPos.y, fromPos.z, from.yRot, from.xRot)
    }

    private fun syncFromPos(player: ServerPlayer, world: Level, pos: Vec3, yaw: Float, pitch: Float) {
      if (player.level() != world && world is ServerLevel) {
        player.setServerLevel(world)
      }

      player.absSnapTo(pos.x, pos.y, pos.z, yaw, pitch)
    }

    @JvmStatic
    fun initLaserTracker() {
      // If a chunk is loaded with a level greater than 31, lasers will not be ticked and thus will not be removed
      // from the world when their age exceeds the lifetime. Keep track of lasers and remove them manually.
      ServerEntityEvents.ENTITY_LOAD.register { entity, _ ->
        if (entity is LaserEntity) {
          trackedLasers.add(entity)
        }
      }

      ServerEntityEvents.ENTITY_UNLOAD.register { entity, _ ->
        if (entity is LaserEntity) {
          trackedLasers.remove(entity)
        }
      }

      ServerTickEvents.END_SERVER_TICK.register(ServerTickEvents.EndTick { server ->
        val time = server.overworld().gameTime
        if (isCleanupTick(time, lifetime)) {
          cleanupLasers(time - lifetime)
        }
      })
    }

    /** Check for lasers that should've been removed every 10 seconds, with the default lifetime of 5 seconds. */
    fun isCleanupTick(time: Long, lifetime: Int) = time % (lifetime * 2L).coerceAtLeast(1) == 0L

    private fun cleanupLasers(expireThreshold: Long) {
      val toRemove = trackedLasers.filter { it.spawnTime < expireThreshold }

      if (toRemove.isNotEmpty()) {
        val worstChunk = if (toRemove.size > 10) findWorstLaserChunk(toRemove) else null
        val worstChunkStr = worstChunk?.let { (world, pos, count) -> " ($count in chunk $pos in $world)" } ?: ""
        Plethora.log.info("Removing {} expired lasers{}", toRemove.size, worstChunkStr)

        toRemove.forEach { laser -> (laser.level() as? ServerLevel)?.let { laser.kill(it) } }
      }
    }

    private fun findWorstLaserChunk(lasers: List<LaserEntity>): Triple<Identifier, ChunkPos, Int>? {
      val laserChunks = lasers.groupBy { Pair(it.level().dimension().identifier(), it.chunkPosition()) }
      val worst = laserChunks.maxByOrNull { it.value.size } ?: return null
      return Triple(worst.key.first, worst.key.second, worst.value.size)
    }
  }
}
