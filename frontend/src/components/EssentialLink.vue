<template>
  <q-item
    clickable
    v-ripple
    :to="link"
    exact
    active-class="bg-primary text-white rounded-borders"
    class="q-mx-sm q-my-xs rounded-borders"
  >
    <q-item-section v-if="icon" avatar>
      <q-icon :name="icon" />
    </q-item-section>

    <q-item-section>
      <q-item-label class="text-weight-medium">{{ title }}</q-item-label>
      <q-item-label v-if="caption" caption class="opacity-80">
        {{ caption }}
      </q-item-label>
    </q-item-section>
  </q-item>
</template>

<script setup lang="ts">
import type { EssentialLinkProps } from "@/types/types";

defineProps<EssentialLinkProps>();
</script>
