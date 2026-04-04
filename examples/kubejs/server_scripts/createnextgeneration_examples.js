ServerEvents.recipes(event => {
  const transitional = 'create:incomplete_precision_mechanism'

  event.recipes.createnextgeneration.depot('minecraft:gold_ingot', [
    'minecraft:iron_ingot',
    'minecraft:magma_block'
  ]).id('kubejs:createnextgeneration/examples/depot_iron_to_gold')

  event.recipes.createnextgeneration.fluid_tank(Fluid.of('minecraft:lava', 250), [
    'minecraft:magma_block',
    Fluid.of('minecraft:water', 250)
  ]).id('kubejs:createnextgeneration/examples/fluid_tank_water_to_lava')

  event.recipes.createnextgeneration.drying('minecraft:dried_kelp', [
    'minecraft:kelp'
  ]).id('kubejs:createnextgeneration/examples/drying_kelp')

  event.recipes.createnextgeneration.freezing('minecraft:snowball', [
    'minecraft:water_bucket'
  ]).id('kubejs:createnextgeneration/examples/freezing_water_bucket')

  event.recipes.createnextgeneration.blazing('minecraft:gold_ingot', [
    'minecraft:raw_gold'
  ]).id('kubejs:createnextgeneration/examples/blazing_raw_gold')

  event.recipes.createnextgeneration.lingering('minecraft:tipped_arrow', [
    'minecraft:arrow'
  ]).id('kubejs:createnextgeneration/examples/lingering_arrow')

  event.recipes.createnextgeneration.power_molding('minecraft:gold_nugget', [
    'minecraft:iron_nugget',
    'minecraft:redstone',
    Fluid.of('minecraft:water', 250)
  ], 'minecraft:iron_ingot').id('kubejs:createnextgeneration/examples/power_molding_gold_nugget')

  event.recipes.create.mixing('minecraft:gold_nugget', [
    'minecraft:iron_nugget'
  ]).hotHeated().id('kubejs:createnextgeneration/examples/hot_heated_mixing')

  event.recipes.create.mixing('minecraft:diamond', [
    'minecraft:coal'
  ]).dragonBreathing().heatOnly().id('kubejs:createnextgeneration/examples/dragon_breath_exact_heat')

  event.recipes.create.sequenced_assembly([
    'minecraft:gold_nugget'
  ], 'minecraft:iron_ingot', [
    event.recipes.createnextgeneration.depot(transitional, [
      transitional,
      'minecraft:magma_block'
    ]),
    event.recipes.createnextgeneration.drying(transitional, [
      transitional
    ])
  ]).transitionalItem(transitional).loops(1).id('kubejs:createnextgeneration/examples/sequenced_cng_steps')
})

ServerEvents.tags('item', event => {
  event.add('createnextgeneration:blaze_burner_catalyst/potential', 'minecraft:diamond')
  event.add('createnextgeneration:blaze_burner_catalyst/gently', 'minecraft:milk_bucket')
  event.add('createnextgeneration:blaze_burner_catalyst/gently_wakeup', 'minecraft:honey_bottle')
  event.add('createnextgeneration:blaze_burner_fuel/ghost', 'minecraft:ghast_tear')
  event.add('createnextgeneration:blaze_burner_fuel/dragon_breath', 'minecraft:dragon_breath')
})