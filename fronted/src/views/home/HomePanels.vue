<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import HomeIcon from '@/components/home/HomeIcon.vue'
import MoodScale from '@/components/home/MoodScale.vue'
import PlanetAvatar from '@/components/home/PlanetAvatar.vue'
import { examples, moods, tags, type HomeState } from './home'
import MbtiPicker from '@/components/common/MbtiPicker.vue'
import { mbtiGroup, mbtiLabel } from '@/mbti'

const props = defineProps<{ home: HomeState }>()
const dialog = ref<HTMLDialogElement>()
const titles = {
  home: '', ai: '小星 · AI 陪伴', friend: '林间有风 · 好友', discover: '遇见同频', community: '星球广场',
  mood: '记录今天的心情', chat: '消息', settings: '隐私与设置', profile: '我的星球', growth: '成长轨迹',
}
const answer = ref('')
const prompts = [
  { text: '今天遇见了很美的晚霞', reply: '真想听听它的样子。是偏橘色的暖光，还是带点粉紫的云？' },
  { text: '想让自己慢下来', reply: '那就把这几分钟留给自己吧。今天有什么事，是可以安心留到明天的？' },
]
const selected = computed(() => prompts.find(option => option.text === answer.value))
const showExample = computed(() => ['ai','friend','community','chat','discover'].includes(props.home.panel))
watch(() => props.home.panel, panel => {
  if (panel === 'home') dialog.value?.close()
  else {
    if (!dialog.value?.open) dialog.value?.showModal()
    if (dialog.value) dialog.value.scrollTop = 0
  }
}, { flush: 'post' })
function close() {
  if (props.home.panel === 'mood') props.home.score = props.home.today?.score
  props.home.open('home')
}
</script>

<template>
  <dialog ref="dialog" class="home-dialog" aria-labelledby="panel-title" @cancel.prevent="close" @click.self="close">
    <div class="panel-body">
      <header>
        <button v-if="home.panel==='friend'" aria-label="返回消息" @click="home.open('chat')"><HomeIcon name="back"/></button>
        <h2 id="panel-title">{{ titles[home.panel] }}</h2>
        <small v-if="showExample && home.data.showExamples">示例</small>
        <button class="panel-close" aria-label="关闭" @click="close"><HomeIcon name="close"/></button>
      </header>
      <form v-if="home.panel === 'profile'" @submit.prevent="home.saveProfile">
        <div class="profile-line"><PlanetAvatar kind="lilac"/><div><strong>{{ home.account.username }}</strong><p>星球编号 {{ home.account.id }}</p></div></div>
        <label class="nickname-field">显示昵称<input v-model="home.profile.nickname" :placeholder="home.account.username" maxlength="16" autocomplete="off"/></label>
        <template v-if="home.account.role === 'USER'">
          <div class="label-line">
            <strong>我的人格 · <span :data-mbti="mbtiGroup(home.planet.current?.type)">{{ home.planet.current?.type ? mbtiLabel(home.planet.current.type) : home.planet.failed ? '读取失败' : '尚未选择' }}</span></strong>
            <RouterLink class="quiet-link" to="/onboarding">{{ home.planet.failed ? '重新读档' : '管理人格档案' }} →</RouterLink>
          </div>
          <p v-if="home.planet.current?.confirmedAt" class="panel-note">
            {{ home.planet.sourceLabel }} · {{ home.planet.current.confirmedAt.slice(0, 10) }}
          </p>
          <p class="panel-note">人格档案随账号保存，昵称仅保存在此浏览器中。</p>
        </template>
        <template v-else>
          <div class="label-line">我的人格 <button type="button" class="quiet-link" @click="home.profile.type = ''">清除选择</button></div>
          <MbtiPicker v-model="home.profile.type"/>
          <p class="panel-note">昵称和手动选择的人格仅保存在此浏览器中。</p>
        </template>
        <button class="home-action">保存资料</button>
      </form>
      <form v-else-if="home.panel === 'mood'" @submit.prevent="home.saveMood">
        <MoodScale v-model="home.score"/>
        <p>还有哪些感受？（选填）</p>
        <div class="type-grid">
          <label v-for="tag in tags" :key="tag"><input v-model="home.labels" type="checkbox" :value="tag"/><span>{{ tag }}</span></label>
        </div>
        <p class="panel-note">每天保留一条自评，可随时修改，仅保存在此浏览器中。</p>
        <button class="home-action" :disabled="!home.score">保存心情</button>
      </form>
      <template v-else-if="home.panel === 'settings'">
        <RouterLink class="outline-action" to="/profile/security" @click="close"><HomeIcon name="lock"/>账号安全与修改密码<HomeIcon name="right"/></RouterLink>
        <label class="label-line">首页展示示例内容<input v-model="home.data.showExamples" type="checkbox"/></label>
        <p class="panel-note">最近对话、同频推荐和广场内容用于预览。关闭后仅显示真实记录。</p>
        <p>本机数据</p>
        <p class="panel-note">心情自评和显示偏好保存在当前浏览器中，退出后仍会保留。</p>
        <p v-if="home.account.role === 'USER'" class="panel-note">已保存的个人资料、人格档案、问卷答案和进度随账号保存。</p>
        <button class="outline-action" @click="home.open('growth')">管理心情记录<HomeIcon name="right"/></button>
      </template>
      <template v-else-if="home.panel === 'growth'">
        <p v-if="!home.history.length" class="panel-note">还没有记录。今天过得怎么样？</p>
        <template v-else>
          <p class="panel-note">本机已记录 {{ home.history.length }} 天 · 自评心情</p>
          <div v-for="entry in home.history" :key="entry.date" class="history-row">
            <span>{{ entry.date }}</span>
            <span><strong>{{ moods[entry.score-1] }} · {{ entry.score }}/5</strong><br>{{ entry.tags.join(' · ') }}</span>
            <button class="quiet-link" :aria-label="'移除'+entry.date+'的记录'" @click="delete home.data.records[entry.date]">移除</button>
          </div>
        </template>
        <button class="home-action" @click="home.open('mood')">{{ home.today ? '修改今日心情' : '记录今天的心情' }}</button>
      </template>
      <template v-else-if="showExample && !home.data.showExamples">
        <p class="panel-note">这个功能还未接入在线服务。可在「隐私与设置」中开启示例预览。</p>
        <button class="outline-action" @click="home.open('settings')">打开设置<HomeIcon name="right"/></button>
      </template>
      <template v-else-if="home.panel === 'discover'">
        <div class="profile-line"><PlanetAvatar :kind="home.person.avatar"/><strong>{{ home.person.name }}</strong><span class="home-tag" :data-mbti="mbtiGroup(home.person.type)">{{ mbtiLabel(home.person.type) }}</span></div>
        <p>{{ home.person.bio }}</p>
        <p class="panel-note">{{ home.person.likes.join('　·　') }}</p>
        <button class="outline-action" @click="home.next"><HomeIcon name="refresh"/>换一位</button>
      </template>
      <template v-else-if="home.panel === 'chat'">
        <button v-for="item in examples.chats" :key="item.id" class="profile-line" @click="home.open(item.id)">
          <PlanetAvatar :kind="item.avatar"/><strong>{{ item.name }}</strong><span class="home-tag" :data-mbti="mbtiGroup(item.type)">{{ item.id === 'ai' ? 'AI · ' : '' }}{{ mbtiLabel(item.type) }}</span><HomeIcon name="right"/>
        </button>
      </template>
      <template v-else-if="home.panel === 'friend'">
        <p class="preview-bubble sent">上次说的那部电影，这周六有场次。</p>
        <p class="preview-bubble">{{ examples.chats[1].last }}</p>
        <p class="panel-note">这是好友对话示例，尚未连接真人消息服务。</p>
      </template>
      <template v-else-if="home.panel === 'ai'">
        <p class="preview-bubble">{{ examples.chats[0].last }}</p>
        <template v-if="selected">
          <p class="preview-bubble sent">{{ selected.text }}</p>
          <p class="preview-bubble">{{ selected.reply }}</p>
        </template>
        <p class="panel-note">选择一句话预览对话。内容为预设示例，未连接 AI 服务。</p>
        <button v-for="option in prompts" :key="option.text" class="outline-action" @click="answer = option.text">{{ option.text }}</button>
      </template>
      <template v-else-if="home.panel === 'community'">
        <p class="label-line">人格日记</p>
        <article v-for="person in examples.suggestions" :key="person.name">
          <div class="profile-line"><PlanetAvatar :kind="person.avatar"/><strong>{{ person.name }}</strong><span class="home-tag" :data-mbti="mbtiGroup(person.type)">{{ mbtiLabel(person.type) }}</span></div>
          <p>{{ person.bio }}</p>
        </article>
      </template>
    </div>
  </dialog>
</template>
