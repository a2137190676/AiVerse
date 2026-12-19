import { useCallback, useEffect, useMemo, useRef, useState } from "react";
import { useParams } from "react-router";
import { useQuery, useQueryClient } from "@tanstack/react-query";
import {
  ArrowDown,
  ArrowUp,
  Brain,
  ChevronRight,
  CircleAlert,
  Globe,
  Loader2,
  Sparkles,
  UserRound,
  Wrench,
} from "lucide-react";
import dayjs from "dayjs";
import { toast } from "sonner";
import {
  activateSession,
  getSession,
  listFiles,
  listMessages,
  listModels,
  listRoles,
  listWorkspaces,
  sendMessage,
  setReasoningEffort,
  setSessionModel,
  setSessionRole,
  setWebSearch,
  getWebSearch,
  subscribeSessionStream,
} from "~/services/api";
import { REASONING_EFFORTS, type MessageDto } from "~/types/core";
import { Shell } from "~/components/Shell";
import { Dropdown, DropdownItem } from "~/components/Dropdown";
import { McpMenu } from "~/components/McpMenu";
import { Markdown, CopyButton } from "~/components/Markdown";
import { AttachmentList } from "~/components/Attachments";

/** 后台任务完成通知的前缀（与 App 端 BACKGROUND_NOTIFICATION_PREFIX 一致）：不算用户发言，不作为轮首。 */
const BG_NOTIFICATION_PREFIX = "[系统通知 - 非用户输入]";

function Avatar() {
  return (
    <span className="mt-0.5 flex h-8 w-8 shrink-0 items-center justify-center rounded-xl bg-accent text-accent-fg">
      <Sparkles className="h-4 w-4" />
    </span>
  );
}

/** 思考过程块：不再各自折叠——整轮过程已经由轮头的开关统一收起/展开。 */
function ReasoningBlock({ text }: { text: string }) {
  return (
    <div className="rounded-xl border border-line bg-surface2/60 text-xs text-muted">
      <div className="flex items-center gap-1.5 px-3 py-2 text-faint">
        <Brain className="h-3.5 w-3.5" />
        思考过程
      </div>
      <div className="max-h-72 overflow-auto whitespace-pre-wrap break-words border-t border-line px-3 py-2 leading-relaxed">
        {text}
      </div>
    </div>
  );
}

function ToolCard({ m }: { m: MessageDto }) {
  return (
    <details className="group anim-in ml-11 max-w-[min(100%,46rem)] rounded-xl border border-line bg-surface text-xs">
      <summary className="flex cursor-pointer list-none items-center gap-2 px-3 py-2 select-none [&::-webkit-details-marker]:hidden">
        <span
          className={`flex h-5 w-5 items-center justify-center rounded-md ${
            m.isError ? "bg-danger/15 text-danger" : "bg-accent-soft text-accent"
          }`}
        >
          {m.isError ? <CircleAlert className="h-3 w-3" /> : <Wrench className="h-3 w-3" />}
        </span>
        <span className="min-w-0 flex-1 truncate font-medium">
          {m.toolName ?? "工具"}
          {m.isError ? "（失败）" : ""}
        </span>
        <ChevronRight className="h-3.5 w-3.5 text-faint transition-transform group-open:rotate-90" />
      </summary>
      {m.content ? (
        <pre className="max-h-64 overflow-auto whitespace-pre-wrap break-words border-t border-line px-3 py-2 font-mono text-[11.5px] leading-relaxed text-muted">
          {m.content}
        </pre>
      ) : (
        <div className="border-t border-line px-3 py-2 text-faint">无输出</div>
      )}
    </details>
  );
}

/** 带附件的工具消息（sendFile / generateImage / editImage）：文件就是结果本身，常显在整轮折叠之外。 */
function ToolAttachmentsCard({ m }: { m: MessageDto }) {
  return (
    <div className="anim-in ml-11 max-w-[min(100%,46rem)] rounded-xl border border-line bg-surface text-xs">
      <div className="flex items-center gap-2 px-3 py-2">
        <span
          className={`flex h-5 w-5 items-center justify-center rounded-md ${
            m.isError ? "bg-danger/15 text-danger" : "bg-accent-soft text-accent"
          }`}
        >
          {m.isError ? <CircleAlert className="h-3 w-3" /> : <Wrench className="h-3 w-3" />}
        </span>
        <span className="min-w-0 flex-1 truncate font-medium">
          {m.toolName ?? "文件"}
          {m.isError ? "（失败）" : ""}
        </span>
      </div>
      <div className="px-3 pb-2">
        <AttachmentList attachments={m.attachments ?? []} />
      </div>
    </div>
  );
}

function MessageItem({ m, hideReasoning = false }: { m: MessageDto; hideReasoning?: boolean }) {
  if (m.role === "TOOL") {
    if (m.attachments?.length) return <ToolAttachmentsCard m={m} />;
    return <ToolCard m={m} />;
  }

  if (m.role === "USER") {
    const attachments = m.attachments ?? [];
    return (
      <div className="anim-in group flex flex-col items-end">
        <div className="max-w-[85%] md:max-w-[75%]">
          {(m.content || attachments.length === 0) && (
            <div className="whitespace-pre-wrap break-words rounded-2xl rounded-br-md border border-line bg-surface2 px-4 py-2.5 text-[15px] leading-relaxed text-fg">
              {m.content}
            </div>
          )}
          {attachments.length > 0 && <AttachmentList attachments={attachments} alignEnd />}
          <div className="mt-1 flex items-center justify-end gap-2 pr-1 text-[11px] text-faint">
            <CopyButton text={m.content} className="md:opacity-0 md:transition-opacity md:group-hover:opacity-100" />
            <span>{dayjs(m.timestamp).format("HH:mm")}</span>
          </div>
        </div>
      </div>
    );
  }

  // ASSISTANT / SYSTEM：仅带工具调用的空消息不再渲染成「（空）」
  if (!m.content && !m.reasoning && !(m.attachments?.length)) {
    if (m.toolCallsJson) return null;
  }

  const attachments = m.attachments ?? [];
  return (
    <div className="anim-in group flex gap-3">
      <Avatar />
      <div className="min-w-0 flex-1">
        {!hideReasoning && m.reasoning?.trim() && <ReasoningBlock text={m.reasoning} />}
        {m.content ? (
          <Markdown>{m.content}</Markdown>
        ) : (
          !m.reasoning && attachments.length === 0 && <span className="text-sm text-faint">（空）</span>
        )}
        {attachments.length > 0 && <AttachmentList attachments={attachments} />}
        {m.content && (
          <div className="mt-1.5 flex items-center gap-2 text-[11px] text-faint opacity-100 md:opacity-0 md:transition-opacity md:group-hover:opacity-100">
            <span>{dayjs(m.timestamp).format("HH:mm")}</span>
            <CopyButton text={m.content} />
          </div>
        )}
      </div>
    </div>
  );
}

/** 一轮任务：轮首用户消息 + 其后的全部消息（助手 / 工具 / 压缩卡片等）。 */
interface Turn {
  key: string;
  user: MessageDto | null;
  messages: MessageDto[];
}

type ProcessItem =
  | { kind: "message"; message: MessageDto }
  | { kind: "reasoning"; id: string; text: string };

/** 按用户消息切轮；后台通知与压缩标记不算用户发言，归入当前轮。 */
function splitTurns(messages: MessageDto[]): { leading: MessageDto[]; turns: Turn[] } {
  const leading: MessageDto[] = [];
  const turns: Turn[] = [];
  let cur: Turn | null = null;
  for (const m of messages) {
    const isTurnStart =
      m.role === "USER" && !(m.content ?? "").startsWith(BG_NOTIFICATION_PREFIX) && !m.isCompactionMarker;
    if (isTurnStart) {
      if (cur) turns.push(cur);
      cur = { key: `turn:${m.id}`, user: m, messages: [] };
    } else if (cur) {
      cur.messages.push(m);
    } else {
      leading.push(m);
    }
  }
  if (cur) turns.push(cur);
  return { leading, turns };
}

function isSystemCard(m: MessageDto): boolean {
  return !!m.isCompactionMarker || !!m.isContextSummary;
}

/**
 * 一轮的呈现口径与 App 端一致：
 * - result：轮内最后一条有正文的普通助手消息，常显；
 * - process：其余过程项（思考、工具行、中间正文、压缩卡片），收进轮头一个总开关；
 * - persistent：带附件的工具行（结果正文/生成文件），不参与折叠，始终可见。
 */
function buildTurnView(turn: Turn): {
  result: MessageDto | null;
  process: ProcessItem[];
  persistent: MessageDto[];
} {
  const body = turn.messages;
  let result: MessageDto | null = null;
  for (let i = body.length - 1; i >= 0; i--) {
    const m = body[i];
    if (m.role === "ASSISTANT" && !isSystemCard(m) && (m.content ?? "").trim().length > 0) {
      result = m;
      break;
    }
  }
  const process: ProcessItem[] = [];
  const persistent: MessageDto[] = [];
  for (const m of body) {
    if (result && m.id === result.id) {
      if (m.reasoning?.trim()) process.push({ kind: "reasoning", id: m.id, text: m.reasoning });
      continue;
    }
    const hasAttachments = (m.attachments?.length ?? 0) > 0;
    if (m.role === "TOOL" && hasAttachments) {
      persistent.push(m);
      continue;
    }
    if (m.role === "ASSISTANT") {
      const hasText = !!(m.content ?? "").trim();
      const hasReasoning = !!(m.reasoning ?? "").trim();
      if (!hasText && !hasReasoning && !hasAttachments) continue; // 只有 toolCallsJson 的空壳
      if (!hasText && !hasReasoning && hasAttachments) {
        persistent.push(m);
        continue;
      }
    }
    process.push({ kind: "message", message: m });
  }
  return { result, process, persistent };
}

function TurnBlock({ turn, active }: { turn: Turn; active: boolean }) {
  // 默认：执行中的轮展开、已完成的轮收起；用户点过开关后以手动选择为准。
  const [manualOpen, setManualOpen] = useState<boolean | null>(null);
  const open = manualOpen ?? active;
  const view = useMemo(() => buildTurnView(turn), [turn]);
  const hasProcess = view.process.length > 0;

  return (
    <div className="space-y-3">
      {turn.user && <MessageItem m={turn.user} />}

      {hasProcess && (
        <div className="anim-in">
          <button
            type="button"
            onClick={() => setManualOpen(!open)}
            aria-expanded={open}
            className="flex w-full items-center gap-2 rounded-xl border border-line bg-surface px-3 py-2 text-left text-xs transition-colors hover:bg-surface2"
          >
            {active ? (
              <Loader2 className="h-3.5 w-3.5 shrink-0 animate-spin text-accent" />
            ) : (
              <span className="flex h-3.5 w-3.5 shrink-0 items-center justify-center rounded-full bg-accent-soft text-[9px] text-accent">
                ✓
              </span>
            )}
            <span className="font-medium text-fg/90">{active ? "执行中" : "已完成"}</span>
            <span className="text-faint">· {view.process.length} 个过程</span>
            <ChevronRight
              className={`ml-auto h-3.5 w-3.5 shrink-0 text-faint transition-transform ${open ? "rotate-90" : ""}`}
            />
          </button>
          {open && (
            <div className="mt-2 ml-2 space-y-3 border-l-2 border-line pl-3">
              {view.process.map((item) =>
                item.kind === "reasoning" ? (
                  <ReasoningBlock key={`${item.id}#reasoning`} text={item.text} />
                ) : item.message.role === "TOOL" ? (
                  <ToolCard key={item.message.id} m={item.message} />
                ) : (
                  <MessageItem key={item.message.id} m={item.message} />
                ),
              )}
            </div>
          )}
        </div>
      )}

      {view.persistent.map((m) =>
        m.role === "TOOL" ? (
          <ToolAttachmentsCard key={m.id} m={m} />
        ) : (
          <MessageItem key={m.id} m={m} />
        ),
      )}

      {view.result && <MessageItem key={view.result.id} m={view.result} hideReasoning />}
    </div>
  );
}

function Thinking() {
  return (
    <div className="anim-in flex gap-3">
      <Avatar />
      <div className="dots flex h-8 items-center">
        <span />
        <span />
        <span />
      </div>
    </div>
  );
}

function EmptyChat() {
  return (
    <div className="anim-in flex flex-col items-center py-24 text-center">
      <span className="flex h-14 w-14 items-center justify-center rounded-2xl bg-accent-soft text-accent">
        <Sparkles className="h-7 w-7" />
      </span>
      <p className="mt-4 text-sm font-medium">还没有消息</p>
      <p className="mt-1 text-xs text-faint">在下方输入内容，开始对话</p>
    </div>
  );
}

/** 头部：模型选择器 */
function ModelMenu({ sessionId, current }: { sessionId: string; current?: string | null }) {
  const queryClient = useQueryClient();
  const { data } = useQuery({ queryKey: ["models"], queryFn: listModels });
  const providers = useMemo(
    () => (data ?? []).filter((p) => p.isEnabled && p.models.length > 0),
    [data],
  );
  // 展开成「provider×model」扁平列表
  const options = useMemo(
    () =>
      providers.flatMap((p) =>
        p.models.map((m) => ({ providerId: p.id, providerName: p.name, model: m })),
      ),
    [providers],
  );

  async function pick(close: () => void, providerId: string, model: string) {
    close();
    try {
      await setSessionModel(sessionId, providerId, model);
      queryClient.invalidateQueries({ queryKey: ["session", sessionId] });
    } catch (e) {
      console.error(e);
      toast.error("切换模型失败");
    }
  }

  return (
    <Dropdown
      icon={<Sparkles className="h-[18px] w-[18px]" />}
      label="模型"
      value={current}
    >
      {(close) =>
        options.length === 0 ? (
          <p className="px-2.5 py-3 text-center text-xs text-faint">暂无可用模型</p>
        ) : (
          options.map((o) => {
            const active = current === o.model;
            return (
              <DropdownItem
                key={`${o.providerId}:${o.model}`}
                active={active}
                onClick={() => pick(close, o.providerId, o.model)}
              >
                <span className="block truncate">{o.model}</span>
                <span className="block truncate text-[11px] text-faint">{o.providerName}</span>
              </DropdownItem>
            );
          })
        )
      }
    </Dropdown>
  );
}

/** 头部：思考强度选择器 */
function ReasoningMenu({
  sessionId,
  current,
}: {
  sessionId: string;
  current?: string | null;
}) {
  const queryClient = useQueryClient();
  async function pick(close: () => void, effort: string) {
    close();
    try {
      await setReasoningEffort(sessionId, effort);
      queryClient.invalidateQueries({ queryKey: ["session", sessionId] });
    } catch (e) {
      console.error(e);
      toast.error("设置思考强度失败");
    }
  }

  return (
    <Dropdown
      icon={<Brain className="h-[18px] w-[18px]" />}
      label="思考强度"
      value={current}
    >
      {(close) =>
        REASONING_EFFORTS.map((e) => (
          <DropdownItem
            key={e}
            active={current === e}
            onClick={() => pick(close, e)}
          >
            {e}
          </DropdownItem>
        ))
      }
    </Dropdown>
  );
}

/** 头部：角色选择器 */
function RoleMenu({ sessionId }: { sessionId: string }) {
  const queryClient = useQueryClient();
  const { data } = useQuery({ queryKey: ["roles"], queryFn: listRoles });
  const roles = data ?? [];

  async function pick(close: () => void, roleId: string) {
    close();
    try {
      await setSessionRole(sessionId, roleId);
      queryClient.invalidateQueries({ queryKey: ["session", sessionId] });
    } catch (e) {
      console.error(e);
      toast.error("切换角色失败");
    }
  }

  return (
    <Dropdown icon={<UserRound className="h-[18px] w-[18px]" />} label="角色">
      {(close) =>
        roles.length === 0 ? (
          <p className="px-2.5 py-3 text-center text-xs text-faint">暂无角色</p>
        ) : (
          roles.map((r) => (
            <DropdownItem
              key={r.id}
              onClick={() => pick(close, r.id)}
            >
              <span className="block truncate">{r.name}</span>
              {r.description && (
                <span className="block truncate text-[11px] text-faint">{r.description}</span>
              )}
            </DropdownItem>
          ))
        )
      }
    </Dropdown>
  );
}

export default function Chat() {
  const { id } = useParams();
  const queryClient = useQueryClient();
  const [streaming, setStreaming] = useState<string | null>(null);
  const [streamingReasoning, setStreamingReasoning] = useState<string | null>(null);
  // 当前流式助手消息落库后的 id：消息列表里同一 id 的行先隐藏，避免「DB 一份 + 流式一份」显示成两份
  const [streamingId, setStreamingId] = useState<string | null>(null);
  // 发送新消息时，上一条助手回复可能还只在流式气泡里、尚未进消息缓存：
  // 先把它暂存为普通消息，避免清掉气泡后旧回答短暂消失、新消息插到上一条提问下面再跳回去。
  const [carryOver, setCarryOver] = useState<MessageDto[]>([]);
  // 刚发出的用户消息先乐观展示在最底部，服务端列表出现后自动撤掉，避免位置来回跳。
  const [pendingUser, setPendingUser] = useState<{
    id: string;
    content: string;
    timestamp: number;
    afterCount: number;
  } | null>(null);
  const [waiting, setWaiting] = useState(false);
  const [input, setInput] = useState("");
  const [pending, setPending] = useState(false);
  const [showJump, setShowJump] = useState(false);
  const [webSearch, setWebSearchOn] = useState<boolean | null>(null);
  const [fileMenuOpen, setFileMenuOpen] = useState(false);
  const scrollRef = useRef<HTMLDivElement>(null);
  const bottomRef = useRef<HTMLDivElement>(null);
  const stickRef = useRef(true);
  const taRef = useRef<HTMLTextAreaElement>(null);
  const streamingIdRef = useRef<string | null>(null);

  const { data: session } = useQuery({
    queryKey: ["session", id],
    queryFn: () => getSession(id!),
    enabled: !!id,
    retry: false,
  });

  const { data: workspaceData } = useQuery({
    queryKey: ["workspaces"],
    queryFn: listWorkspaces,
  });
  const workspaceLabel = workspaceData?.workspaces.find(
    (w) => w.path === session?.workspacePath,
  )?.label;

  // 直接打开 URL 或从别的项目点进来时，把服务端当前工作区切到本会话的目录；
  // 否则 @ 文件列表和 Bash/文件工具会继续用上一个项目。
  useEffect(() => {
    if (!id) return;
    activateSession(id)
      .then(() => {
        queryClient.invalidateQueries({ queryKey: ["workspaces"] });
        queryClient.invalidateQueries({ queryKey: ["files"] });
      })
      .catch((e) => console.error(e));
  }, [id, queryClient]);

  const { data: messages, isLoading, refetch } = useQuery({
    queryKey: ["messages", id],
    queryFn: () => listMessages(id!),
    enabled: !!id,
  });

  const { data: files } = useQuery({
    queryKey: ["files"],
    queryFn: listFiles,
    enabled: fileMenuOpen,
  });

  const { data: ws } = useQuery({
    queryKey: ["web-search"],
    queryFn: getWebSearch,
  });
  useEffect(() => {
    if (ws) setWebSearchOn(ws.enabled);
  }, [ws]);

  // 发送后用户消息由 App 异步落库，首次 refetch 可能早于写入；等待/运行期间定时补刷，
  // 即使 SSE 暂时断开也能尽快把刚发送的消息、工具行与最终回复显示出来。
  const busy = waiting || streaming !== null;
  useEffect(() => {
    if (!id || !busy) return;
    const timer = window.setInterval(() => {
      refetch();
    }, 1000);
    return () => window.clearInterval(timer);
  }, [id, busy, refetch]);

  // 服务端消息列表已经包含同 id 的正式消息后，撤掉暂存的旧流式回复
  useEffect(() => {
    if (carryOver.length === 0) return;
    const ids = new Set((messages ?? []).map((m) => m.id));
    const remain = carryOver.filter((m) => !ids.has(m.id));
    if (remain.length !== carryOver.length) setCarryOver(remain);
  }, [messages, carryOver]);

  // 服务端列表出现刚发出的用户消息后，撤掉本地乐观消息
  useEffect(() => {
    if (!pendingUser || !messages) return;
    const confirmed = messages
      .slice(pendingUser.afterCount)
      .some((m) => m.role === "USER" && m.content === pendingUser.content);
    if (confirmed) setPendingUser(null);
  }, [messages, pendingUser]);

  useEffect(() => {
    if (!id) return;
    // 切换会话时清掉上一个会话残留的流式/等待/乐观状态
    setStreaming(null);
    setStreamingReasoning(null);
    setStreamingId(null);
    streamingIdRef.current = null;
    setCarryOver([]);
    setPendingUser(null);
    setWaiting(false);
    const unsub = subscribeSessionStream(
      id,
      (event) => {
        if (event.type === "streaming") {
          setWaiting(false);
          if (event.messageId) {
            streamingIdRef.current = event.messageId;
            setStreamingId(event.messageId);
          }
          setStreaming(String(event.content ?? ""));
          const reasoning = (event.reasoning ?? "").trim();
          setStreamingReasoning(reasoning ? reasoning : null);
        } else if (event.type === "message" || event.type === "completed" || event.type === "error") {
          if (event.type !== "message") setWaiting(false);
          if (event.type === "completed") {
            // completed 可能略早于消息落库：先刷一轮再撤流式气泡，随后补刷一次兜底，
            // 期间同一 messageId 的 DB 行仍被过滤，不会出现两份。
            const finishedId = streamingIdRef.current;
            refetch().finally(() => {
              // 如果这期间用户已经发了新消息，不要把新一轮的流式状态清掉
              if (streamingIdRef.current === finishedId) {
                streamingIdRef.current = null;
                setStreaming(null);
                setStreamingReasoning(null);
                setStreamingId(null);
              }
              window.setTimeout(() => refetch(), 500);
            });
          } else {
            refetch();
            streamingIdRef.current = null;
            setStreaming(null);
            setStreamingReasoning(null);
            setStreamingId(null);
          }
        }
      },
      () => refetch(),
    );
    return unsub;
  }, [id, refetch]);

  const scrollToBottom = useCallback((smooth = true) => {
    bottomRef.current?.scrollIntoView({ behavior: smooth ? "smooth" : "auto", block: "end" });
  }, []);

  // 仅当用户本来就在底部附近时才自动跟随，避免阅读历史时被拉走
  useEffect(() => {
    if (stickRef.current) scrollToBottom(streaming === null);
  }, [messages, streaming, waiting, pendingUser, scrollToBottom]);

  function onScroll() {
    const el = scrollRef.current;
    if (!el) return;
    const near = el.scrollHeight - el.scrollTop - el.clientHeight < 120;
    stickRef.current = near;
    setShowJump(!near);
  }

  // 输入框自适应高度
  useEffect(() => {
    const ta = taRef.current;
    if (!ta) return;
    ta.style.height = "auto";
    ta.style.height = `${Math.min(ta.scrollHeight, 200)}px`;
  }, [input]);

  async function onSend() {
    const content = input.trim();
    if (!content || !id || pending) return;
    const now = Date.now();
    const baseMessages = queryClient.getQueryData<MessageDto[]>(["messages", id]) ?? messages ?? [];
    // 上一条回复若还只在流式气泡里（尚未轮询进消息列表），先固化下来放在新消息前面，
    // 否则气泡一清，旧回答会短暂消失，新消息就临时排到了上一条提问下面。
    if (streaming && streamingId) {
      const exists = baseMessages.some((m) => m.id === streamingId);
      const alreadyCarried = carryOver.some((m) => m.id === streamingId);
      if (!exists && !alreadyCarried) {
        const carried: MessageDto = {
          id: streamingId,
          sessionId: id,
          role: "ASSISTANT",
          content: streaming,
          reasoning: streamingReasoning ?? undefined,
          timestamp: now,
        };
        setCarryOver((prev) => [...prev, carried]);
      }
    }
    setPendingUser({
      id: `pending:${now}`,
      content,
      timestamp: now,
      afterCount: baseMessages.length,
    });
    setInput("");
    setPending(true);
    setWaiting(true);
    streamingIdRef.current = null;
    setStreaming(null);
    setStreamingReasoning(null);
    setStreamingId(null);
    stickRef.current = true;
    try {
      await sendMessage(id, content);
      refetch();
      window.setTimeout(() => refetch(), 600);
    } catch (e) {
      console.error(e);
      setPendingUser(null);
      setWaiting(false);
      setInput((cur) => cur || content);
      toast.error("发送失败，请检查与 App 的连接后重试");
    } finally {
      setPending(false);
    }
  }

  async function toggleWebSearch() {
    const next = !(webSearch ?? false);
    setWebSearchOn(next);
    try {
      await setWebSearch(next);
    } catch (e) {
      console.error(e);
      setWebSearchOn(!next);
      toast.error("联网搜索开关设置失败");
    }
  }

  function onInputChange(e: React.ChangeEvent<HTMLTextAreaElement>) {
    const v = e.target.value;
    setInput(v);
    // 输入 @ 触发文件引用菜单（仅末尾字符为 @ 时）
    if (v.endsWith("@")) setFileMenuOpen(true);
  }

  // 失焦时延迟收起，给菜单项点击留出时间
  function onInputBlur() {
    setTimeout(() => setFileMenuOpen(false), 150);
  }

  function pickFile(path: string) {
    setFileMenuOpen(false);
    setInput((cur) => (cur.endsWith("@") ? `${cur.slice(0, -1)}@${path} ` : `${cur}@${path} `));
    taRef.current?.focus();
  }

  const filteredFiles = useMemo(() => {
    const all = files ?? [];
    if (!fileMenuOpen) return [];
    // 用 @ 之后的文字过滤
    const m = /@([^\s@]*)$/.exec(input);
    const kw = (m?.[1] ?? "").toLowerCase();
    return all
      .filter((f) => !f.isDir && (!kw || f.path.toLowerCase().includes(kw)))
      .slice(0, 30);
  }, [files, fileMenuOpen, input]);

  // 流式气泡已展示的助手消息从历史列表隐藏（按 messageId 去重）；
  // 再补上暂存的旧回复与刚发出的乐观用户消息，保证新消息始终排在上一条回答下面。
  const visibleMessages = useMemo(() => {
    const base = (messages ?? []).filter((m) => !(streamingId && m.id === streamingId));
    const seen = new Set(base.map((m) => m.id));
    const list = base.slice();
    for (const m of carryOver) {
      if (!seen.has(m.id)) {
        list.push(m);
        seen.add(m.id);
      }
    }
    if (pendingUser) {
      const confirmedByServer = (messages ?? [])
        .slice(pendingUser.afterCount)
        .some((m) => m.role === "USER" && m.content === pendingUser.content);
      if (!confirmedByServer) {
        list.push({
          id: pendingUser.id,
          sessionId: id ?? "",
          role: "USER",
          content: pendingUser.content,
          timestamp: pendingUser.timestamp,
        });
      }
    }
    return list;
  }, [messages, streamingId, carryOver, pendingUser, id]);
  const { leading, turns } = useMemo(() => splitTurns(visibleMessages), [visibleMessages]);
  const lastTurnKey = turns.length
    ? turns[turns.length - 1].key
    : leading.length
      ? "__leading__"
      : null;
  const streamingVisible = streaming !== null;

  const isTouch =
    typeof window !== "undefined" && window.matchMedia?.("(pointer: coarse)").matches;

  const subtitle = [
    workspaceLabel,
    session?.model,
    session?.mode,
    id ? `#${id.slice(0, 8)}` : null,
  ]
    .filter(Boolean)
    .join(" · ");

  return (
    <Shell
      activeId={id}
      title={session?.title || "会话"}
      subtitle={subtitle}
      actions={
        id ? (
          <div className="flex items-center gap-0.5">
            <ModelMenu sessionId={id} current={session?.model} />
            <ReasoningMenu sessionId={id} current={session?.reasoningEffort} />
            <RoleMenu sessionId={id} />
            <McpMenu />
          </div>
        ) : null
      }
    >
      <div className="relative flex min-h-0 flex-1 flex-col">
        <main ref={scrollRef} onScroll={onScroll} className="min-h-0 flex-1 overflow-y-auto">
          <div className="mx-auto w-full max-w-3xl space-y-5 px-4 py-6 md:px-6">
            {isLoading && (
              <div className="space-y-6">
                {[0, 1, 2].map((i) => (
                  <div key={i} className="flex gap-3">
                    <div className="skeleton h-8 w-8 rounded-xl" />
                    <div className="flex-1 space-y-2">
                      <div className="skeleton h-3 w-2/3 rounded" />
                      <div className="skeleton h-3 w-full rounded" />
                      <div className="skeleton h-3 w-5/6 rounded" />
                    </div>
                  </div>
                ))}
              </div>
            )}

            {messages && messages.length === 0 && visibleMessages.length === 0 && streaming === null && !waiting && <EmptyChat />}

            {leading.length > 0 && (
              <TurnBlock
                turn={{ key: "__leading__", user: null, messages: leading }}
                active={lastTurnKey === "__leading__" && streamingVisible}
              />
            )}

            {turns.map((turn) => (
              <TurnBlock
                key={turn.key}
                turn={turn}
                active={turn.key === lastTurnKey && streamingVisible}
              />
            ))}

            {streaming !== null && (
              <div className="anim-in flex gap-3">
                <Avatar />
                <div className="min-w-0 flex-1">
                  {streamingReasoning && <ReasoningBlock text={streamingReasoning} />}
                  {streaming ? (
                    <div className="caret">
                      <Markdown>{streaming}</Markdown>
                    </div>
                  ) : (
                    <div className="dots flex h-8 items-center">
                      <span />
                      <span />
                      <span />
                    </div>
                  )}
                </div>
              </div>
            )}

            {waiting && streaming === null && <Thinking />}
            <div ref={bottomRef} className="h-px" />
          </div>
        </main>

        {showJump && (
          <button
            onClick={() => {
              stickRef.current = true;
              scrollToBottom();
            }}
            aria-label="回到底部"
            className="anim-in absolute bottom-28 left-1/2 z-10 flex h-9 w-9 -translate-x-1/2 items-center justify-center rounded-full border border-line bg-surface text-muted shadow-card hover:text-fg"
          >
            <ArrowDown className="h-4 w-4" />
          </button>
        )}

        <footer className="safe-b shrink-0 bg-linear-to-t from-bg from-70% to-transparent px-3 pb-3 pt-2 md:px-6">
          <div className="mx-auto max-w-3xl">
            <div className="flex items-end gap-2 rounded-[26px] border border-line bg-surface p-2.5 pl-3 shadow-card transition-colors focus-within:border-accent/50">
              {/* 快捷栏：联网开关 */}
              <button
                type="button"
                onClick={toggleWebSearch}
                aria-pressed={webSearch ?? false}
                aria-label="联网搜索"
                title="联网搜索"
                className={`flex h-9 w-9 shrink-0 items-center justify-center rounded-full transition-colors active:scale-90 ${
                  webSearch
                    ? "bg-accent-soft text-accent"
                    : "text-muted hover:bg-surface2 hover:text-fg"
                }`}
              >
                <Globe className="h-[18px] w-[18px]" />
              </button>

              <textarea
                ref={taRef}
                value={input}
                onChange={onInputChange}
                onBlur={onInputBlur}
                onKeyDown={(e) => {
                  if (e.key !== "Enter" || e.shiftKey) return;
                  if (e.nativeEvent.isComposing || isTouch) return; // 输入法选词 / 手机上回车换行
                  e.preventDefault();
                  onSend();
                }}
                rows={1}
                enterKeyHint={isTouch ? "enter" : "send"}
                placeholder={isTouch ? "输入消息…" : "输入消息，@ 引用文件，Enter 发送"}
                className="max-h-[200px] min-h-[36px] flex-1 resize-none bg-transparent py-1.5 text-[15px] leading-relaxed text-fg outline-none placeholder:text-faint"
              />
              <button
                onClick={onSend}
                disabled={pending || !input.trim()}
                aria-label="发送"
                className="flex h-9 w-9 shrink-0 items-center justify-center rounded-full bg-accent text-accent-fg transition-all hover:brightness-110 active:scale-90 disabled:bg-surface2 disabled:text-faint"
              >
                <ArrowUp className="h-[18px] w-[18px]" strokeWidth={2.4} />
              </button>
            </div>

            {/* @ 文件引用菜单 */}
            {fileMenuOpen && filteredFiles.length > 0 && (
              <div className="anim-in mx-auto mb-2 max-h-56 w-full max-w-3xl overflow-y-auto rounded-xl border border-line bg-surface p-1 shadow-card">
                {filteredFiles.map((f) => (
                  <button
                    key={f.path}
                    type="button"
                    onClick={() => pickFile(f.path)}
                    className="flex w-full items-center gap-2 rounded-lg px-3 py-2 text-left text-sm text-fg/90 transition-colors hover:bg-surface2"
                  >
                    <span className="min-w-0 flex-1 truncate">{f.name}</span>
                    <span className="shrink-0 text-[11px] text-faint">{f.path}</span>
                  </button>
                ))}
              </div>
            )}
          </div>
        </footer>
      </div>
    </Shell>
  );
}
