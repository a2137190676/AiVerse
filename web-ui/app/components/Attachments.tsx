import { useEffect, useState } from "react";
import { createPortal } from "react-dom";
import { toast } from "sonner";
import { Download, Eye, FileText, Loader2, X, ZoomIn, ZoomOut } from "lucide-react";
import { fetchAttachmentBlob } from "~/services/api";
import type { AttachmentDto } from "~/types/core";

const MAX_TEXT_PREVIEW_CHARS = 200_000;
const MAX_TEXT_PREVIEW_BYTES = 512 * 1024;

type PreviewKind = "image" | "text" | "pdf" | null;

function previewKind(a: AttachmentDto): PreviewKind {
  const mime = (a.mimeType || "").toLowerCase();
  const name = (a.fileName || "").toLowerCase();
  if (a.isImage || mime.startsWith("image/") || /\.(png|jpe?g|gif|webp|bmp|svg)$/.test(name)) {
    return "image";
  }
  if (mime === "application/pdf" || name.endsWith(".pdf")) return "pdf";
  if (
    mime.startsWith("text/") ||
    /^(application\/(json|xml|javascript|x-yaml|yaml|x-sh))$/.test(mime) ||
    /\.(txt|md|markdown|json|jsonl|ya?ml|xml|html?|css|scss|js|jsx|ts|tsx|py|java|kt|kts|go|rs|c|cc|cpp|h|hpp|sh|bash|zsh|log|csv|tsv|toml|ini|conf|cfg|sql|gradle|properties)$/.test(
      name,
    )
  ) {
    return "text";
  }
  return null;
}

function formatBytes(n?: number): string {
  if (!n || n <= 0) return "";
  if (n < 1024) return `${n} B`;
  if (n < 1024 * 1024) return `${(n / 1024).toFixed(1)} KB`;
  if (n < 1024 * 1024 * 1024) return `${(n / 1024 / 1024).toFixed(1)} MB`;
  return `${(n / 1024 / 1024 / 1024).toFixed(2)} GB`;
}

function saveBlob(blob: Blob, fileName: string) {
  const url = URL.createObjectURL(blob);
  const a = document.createElement("a");
  a.href = url;
  a.download = fileName || "file";
  document.body.appendChild(a);
  a.click();
  a.remove();
  window.setTimeout(() => URL.revokeObjectURL(url), 10_000);
}

/** 预览弹层挂到 body，避免被消息气泡/滚动容器裁切，并用 ESC 关闭。 */
function ModalPortal({
  title,
  meta,
  onClose,
  onDownload,
  downloading,
  children,
}: {
  title: string;
  meta?: string;
  onClose: () => void;
  onDownload: () => void;
  downloading?: boolean;
  children: React.ReactNode;
}) {
  useEffect(() => {
    const onKey = (e: KeyboardEvent) => {
      if (e.key === "Escape") onClose();
    };
    window.addEventListener("keydown", onKey);
    return () => window.removeEventListener("keydown", onKey);
  }, [onClose]);

  if (typeof document === "undefined") return null;

  return createPortal(
    <div
      className="fixed inset-0 z-[100] flex flex-col bg-black/75 backdrop-blur-sm"
      role="dialog"
      aria-modal="true"
      aria-label={title}
      onMouseDown={(e) => {
        if (e.target === e.currentTarget) onClose();
      }}
    >
      <div className="flex shrink-0 items-center gap-2 border-b border-white/10 px-4 py-3 text-white">
        <span className="min-w-0 flex-1 truncate text-sm font-medium" title={title}>
          {title}
        </span>
        {meta && <span className="shrink-0 text-xs text-white/60">{meta}</span>}
        <button
          type="button"
          onClick={onDownload}
          className="flex h-8 shrink-0 items-center gap-1.5 rounded-lg bg-white/10 px-2.5 text-xs font-medium text-white transition-colors hover:bg-white/20 active:scale-95"
        >
          {downloading ? (
            <Loader2 className="h-3.5 w-3.5 animate-spin" />
          ) : (
            <Download className="h-3.5 w-3.5" />
          )}
          下载
        </button>
        <button
          type="button"
          onClick={onClose}
          aria-label="关闭"
          className="flex h-8 w-8 shrink-0 items-center justify-center rounded-lg text-white/80 transition-colors hover:bg-white/15 hover:text-white"
        >
          <X className="h-4 w-4" />
        </button>
      </div>
      <div className="min-h-0 flex-1 overflow-auto p-3 md:p-5">{children}</div>
    </div>,
    document.body,
  );
}

/** 图片预览：默认适应窗口，点图片或按钮放大到原始尺寸并支持滚动；顶部可下载原图。 */
function ImageLightbox({
  a,
  blob,
  src,
  onClose,
}: {
  a: AttachmentDto;
  blob: Blob;
  src: string;
  onClose: () => void;
}) {
  const [zoomed, setZoomed] = useState(false);
  const [busy, setBusy] = useState(false);

  async function onDownload() {
    if (busy) return;
    setBusy(true);
    try {
      saveBlob(blob, a.fileName);
    } catch (e) {
      console.error(e);
      toast.error("下载失败，请重试");
    } finally {
      setBusy(false);
    }
  }

  return (
    <ModalPortal
      title={a.fileName || "图片"}
      meta={formatBytes(a.sizeBytes)}
      onClose={onClose}
      onDownload={onDownload}
      downloading={busy}
    >
      <div className="flex min-h-full items-center justify-center">
        <img
          src={src}
          alt={a.fileName}
          onClick={() => setZoomed((v) => !v)}
          className={`rounded-lg object-contain shadow-2xl ${
            zoomed ? "max-w-none cursor-zoom-out" : "max-h-[80vh] max-w-full cursor-zoom-in"
          }`}
          title={zoomed ? "点击适应窗口" : "点击放大查看"}
        />
      </div>
      <div className="pointer-events-none fixed inset-x-0 bottom-4 flex justify-center">
        <button
          type="button"
          onClick={() => setZoomed((v) => !v)}
          className="pointer-events-auto flex h-8 items-center gap-1.5 rounded-full bg-black/60 px-3 text-xs text-white backdrop-blur transition-colors hover:bg-black/80"
        >
          {zoomed ? <ZoomOut className="h-3.5 w-3.5" /> : <ZoomIn className="h-3.5 w-3.5" />}
          {zoomed ? "适应窗口" : "放大查看"}
        </button>
      </div>
    </ModalPortal>
  );
}

/** 文本 / PDF 预览弹层：带鉴权拉取文件后本地渲染，顶部可下载原文件。 */
function FilePreviewModal({
  a,
  kind,
  onClose,
}: {
  a: AttachmentDto;
  kind: "text" | "pdf";
  onClose: () => void;
}) {
  const [state, setState] = useState<
    | { status: "loading" }
    | { status: "error" }
    | { status: "ready"; url?: string; text?: string; truncated?: boolean }
  >({ status: "loading" });
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    let cancelled = false;
    let objectUrl: string | null = null;
    setState({ status: "loading" });
    (async () => {
      try {
        const blob = await fetchAttachmentBlob(a.url);
        if (cancelled) return;
        if (kind === "text") {
          const truncated = blob.size > MAX_TEXT_PREVIEW_BYTES;
          const part = truncated ? blob.slice(0, MAX_TEXT_PREVIEW_BYTES) : blob;
          let text = await part.text();
          if (text.length > MAX_TEXT_PREVIEW_CHARS) {
            text = text.slice(0, MAX_TEXT_PREVIEW_CHARS);
          }
          if (!cancelled) setState({ status: "ready", text, truncated });
        } else {
          const pdfBlob =
            blob.type === "application/pdf" ? blob : new Blob([blob], { type: "application/pdf" });
          objectUrl = URL.createObjectURL(pdfBlob);
          if (!cancelled) setState({ status: "ready", url: objectUrl });
        }
      } catch (e) {
        console.error(e);
        if (!cancelled) setState({ status: "error" });
      }
    })();
    return () => {
      cancelled = true;
      if (objectUrl) URL.revokeObjectURL(objectUrl);
    };
  }, [a.url, kind]);

  async function onDownload() {
    if (busy) return;
    setBusy(true);
    try {
      saveBlob(await fetchAttachmentBlob(a.url), a.fileName);
    } catch (e) {
      console.error(e);
      toast.error("下载失败，请重试");
    } finally {
      setBusy(false);
    }
  }

  return (
    <ModalPortal
      title={a.fileName || (kind === "pdf" ? "PDF" : "文本文件")}
      meta={formatBytes(a.sizeBytes)}
      onClose={onClose}
      onDownload={onDownload}
      downloading={busy}
    >
      {state.status === "loading" && (
        <div className="flex h-48 items-center justify-center gap-2 text-sm text-white/70">
          <Loader2 className="h-5 w-5 animate-spin" />
          正在加载…
        </div>
      )}
      {state.status === "error" && (
        <div className="flex h-48 flex-col items-center justify-center gap-3 text-sm text-white/70">
          <p>预览加载失败</p>
          <button
            type="button"
            onClick={onDownload}
            className="flex h-8 items-center gap-1.5 rounded-lg bg-white/10 px-3 text-xs text-white hover:bg-white/20"
          >
            <Download className="h-3.5 w-3.5" />
            直接下载
          </button>
        </div>
      )}
      {state.status === "ready" && kind === "text" && (
        <div className="mx-auto max-w-5xl overflow-hidden rounded-xl bg-surface text-fg shadow-2xl">
          <pre className="max-h-[78vh] overflow-auto whitespace-pre-wrap break-words px-4 py-3 font-mono text-[12.5px] leading-relaxed">
            {state.text}
          </pre>
          {state.truncated && (
            <div className="border-t border-line px-4 py-2 text-[11px] text-faint">
              文件较大，仅预览开头部分；点击右上角「下载」查看完整内容。
            </div>
          )}
        </div>
      )}
      {state.status === "ready" && kind === "pdf" && state.url && (
        <iframe
          title={a.fileName || "PDF 预览"}
          src={state.url}
          className="mx-auto h-[78vh] w-full max-w-5xl rounded-xl bg-white shadow-2xl"
        />
      )}
    </ModalPortal>
  );
}

/** 带鉴权拉取预览图，用于缩略图与灯箱共用同一份 blob。 */
function useAttachmentPreview(a: AttachmentDto) {
  const [blob, setBlob] = useState<Blob | null>(null);
  const [src, setSrc] = useState<string | null>(null);
  const [failed, setFailed] = useState(false);

  useEffect(() => {
    let cancelled = false;
    let objectUrl: string | null = null;
    setBlob(null);
    setSrc(null);
    setFailed(false);
    fetchAttachmentBlob(a.url)
      .then((b) => {
        if (cancelled) return;
        setBlob(b);
        objectUrl = URL.createObjectURL(b);
        setSrc(objectUrl);
      })
      .catch((e) => {
        console.error(e);
        if (!cancelled) setFailed(true);
      });
    return () => {
      cancelled = true;
      if (objectUrl) URL.revokeObjectURL(objectUrl);
    };
  }, [a.url]);

  return { blob, src, failed };
}

/** 图片附件卡：缩略图可点开大图查看，右下角按钮直接下载。 */
function ImageAttachmentCard({ a }: { a: AttachmentDto }) {
  const { blob, src, failed } = useAttachmentPreview(a);
  const [previewOpen, setPreviewOpen] = useState(false);
  const [busy, setBusy] = useState(false);

  async function onDownload() {
    if (busy) return;
    setBusy(true);
    try {
      saveBlob(blob ?? (await fetchAttachmentBlob(a.url)), a.fileName);
    } catch (e) {
      console.error(e);
      toast.error("下载失败，请重试");
    } finally {
      setBusy(false);
    }
  }

  if (failed && !src) {
    return <FileAttachmentBody a={a} />;
  }

  return (
    <>
      <div className="overflow-hidden rounded-xl border border-line bg-surface text-left">
        <button
          type="button"
          onClick={() => src && setPreviewOpen(true)}
          title={`点击查看 ${a.fileName}`}
          className="flex max-h-72 min-h-24 w-full items-center justify-center overflow-hidden bg-surface2/50 transition-colors hover:bg-surface2 active:opacity-90"
        >
          {src ? (
            <img src={src} alt={a.fileName} className="max-h-72 w-full object-contain" />
          ) : (
            <Loader2 className="h-5 w-5 animate-spin text-faint" />
          )}
        </button>
        <div className="flex items-center gap-2 border-t border-line px-3 py-2">
          <span className="min-w-0 flex-1">
            <span className="block truncate text-xs font-medium text-fg">{a.fileName || "图片"}</span>
            <span className="block text-[11px] text-faint">
              {[formatBytes(a.sizeBytes), "点击图片查看"].filter(Boolean).join(" · ")}
            </span>
          </span>
          <button
            type="button"
            onClick={onDownload}
            aria-label={`下载 ${a.fileName}`}
            title="下载原图"
            className="flex h-8 w-8 shrink-0 items-center justify-center rounded-lg text-muted transition-colors hover:bg-surface2 hover:text-fg active:scale-95"
          >
            {busy ? <Loader2 className="h-4 w-4 animate-spin" /> : <Download className="h-4 w-4" />}
          </button>
        </div>
      </div>
      {previewOpen && blob && src && (
        <ImageLightbox a={a} blob={blob} src={src} onClose={() => setPreviewOpen(false)} />
      )}
    </>
  );
}

/** 普通文件行：可预览的类型点主体先预览，非预览类型整行直接下载；右侧单独保留下载按钮。 */
function FileAttachmentBody({ a }: { a: AttachmentDto }) {
  const kind = previewKind(a) === "image" ? null : (previewKind(a) as "text" | "pdf" | null);
  const [previewOpen, setPreviewOpen] = useState<"text" | "pdf" | null>(null);
  const [busy, setBusy] = useState(false);
  const [failed, setFailed] = useState(false);

  async function onDownload() {
    if (busy) return;
    setBusy(true);
    setFailed(false);
    try {
      saveBlob(await fetchAttachmentBlob(a.url), a.fileName);
    } catch (e) {
      console.error(e);
      setFailed(true);
      toast.error("下载失败，请重试");
    } finally {
      setBusy(false);
    }
  }

  function onMainClick() {
    if (kind) {
      setPreviewOpen(kind);
    } else {
      onDownload();
    }
  }

  const hint = kind
    ? "点击查看 · 可下载"
    : failed
      ? "下载失败，点击重试"
      : "点击下载";
  const meta = [formatBytes(a.sizeBytes), hint].filter(Boolean).join(" · ");

  return (
    <>
      <div className="flex w-full items-center gap-1 rounded-xl border border-line bg-surface pr-1 text-left transition-colors hover:bg-surface2/60">
        <button
          type="button"
          onClick={onMainClick}
          title={kind ? `查看 ${a.fileName}` : `下载 ${a.fileName}`}
          className="flex min-w-0 flex-1 items-center gap-2 px-3 py-2 text-left active:scale-[0.99]"
        >
          <span className="flex h-8 w-8 shrink-0 items-center justify-center rounded-lg bg-accent-soft text-accent">
            <FileText className="h-4 w-4" />
          </span>
          <span className="min-w-0 flex-1">
            <span className="block truncate text-xs font-medium text-fg">{a.fileName || "文件"}</span>
            <span className={`block truncate text-[11px] ${failed ? "text-danger" : "text-faint"}`}>
              {meta}
            </span>
          </span>
          {kind && <Eye className="h-3.5 w-3.5 shrink-0 text-faint" aria-hidden />}
        </button>
        <button
          type="button"
          onClick={onDownload}
          aria-label={`下载 ${a.fileName}`}
          title="下载"
          className="flex h-8 w-8 shrink-0 items-center justify-center rounded-lg text-muted transition-colors hover:bg-surface2 hover:text-fg active:scale-95"
        >
          {busy ? <Loader2 className="h-4 w-4 animate-spin" /> : <Download className="h-4 w-4" />}
        </button>
      </div>
      {previewOpen && (
        <FilePreviewModal a={a} kind={previewOpen} onClose={() => setPreviewOpen(null)} />
      )}
    </>
  );
}

/** 消息附件列表：图片走缩略图卡，其余走文件行；可预览类型点击先查看，右侧按钮下载。 */
export function AttachmentList({
  attachments,
  alignEnd = false,
}: {
  attachments: AttachmentDto[];
  alignEnd?: boolean;
}) {
  if (!attachments?.length) return null;
  return (
    <div className={`mt-1.5 flex w-full flex-col gap-1.5 ${alignEnd ? "items-end" : "items-stretch"}`}>
      {attachments.map((a) => (
        <div
          key={`${a.index}:${a.fileName}`}
          className={`w-full ${alignEnd ? "max-w-[85%] md:max-w-[75%]" : "max-w-[min(100%,46rem)]"}`}
        >
          {previewKind(a) === "image" ? <ImageAttachmentCard a={a} /> : <FileAttachmentBody a={a} />}
        </div>
      ))}
    </div>
  );
}