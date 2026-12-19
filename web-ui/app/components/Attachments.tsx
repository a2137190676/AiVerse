import { useEffect, useRef, useState } from "react";
import { Download, FileText, ImageOff, Loader2 } from "lucide-react";
import { fetchAttachmentBlob } from "~/services/api";
import type { AttachmentDto } from "~/types/core";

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

/** 文本/普通文件附件行：文件名 + 大小，整行点击下载。 */
function FileAttachmentRow({ a }: { a: AttachmentDto }) {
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
    } finally {
      setBusy(false);
    }
  }

  const meta = [formatBytes(a.sizeBytes), failed ? "下载失败，点击重试" : "点击下载"]
    .filter(Boolean)
    .join(" · ");

  return (
    <button
      type="button"
      onClick={onDownload}
      title={`下载 ${a.fileName}`}
      className="flex w-full items-center gap-2 rounded-xl border border-line bg-surface px-3 py-2 text-left transition-colors hover:bg-surface2 active:scale-[0.99]"
    >
      <span className="flex h-8 w-8 shrink-0 items-center justify-center rounded-lg bg-accent-soft text-accent">
        <FileText className="h-4 w-4" />
      </span>
      <span className="min-w-0 flex-1">
        <span className="block truncate text-xs font-medium text-fg">{a.fileName || "文件"}</span>
        <span className={`block truncate text-[11px] ${failed ? "text-danger" : "text-faint"}`}>{meta}</span>
      </span>
      {busy ? (
        <Loader2 className="h-4 w-4 shrink-0 animate-spin text-muted" />
      ) : (
        <Download className="h-4 w-4 shrink-0 text-muted" />
      )}
    </button>
  );
}

/** 图片附件卡：带鉴权拉取预览图，整卡点击下载原图。 */
function ImageAttachmentCard({ a }: { a: AttachmentDto }) {
  const [src, setSrc] = useState<string | null>(null);
  const [failed, setFailed] = useState(false);
  const [busy, setBusy] = useState(false);
  const blobRef = useRef<Blob | null>(null);

  useEffect(() => {
    let cancelled = false;
    let objectUrl: string | null = null;
    setSrc(null);
    setFailed(false);
    blobRef.current = null;
    fetchAttachmentBlob(a.url)
      .then((blob) => {
        if (cancelled) return;
        blobRef.current = blob;
        objectUrl = URL.createObjectURL(blob);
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

  async function onDownload() {
    if (busy) return;
    setBusy(true);
    try {
      const blob = blobRef.current ?? (await fetchAttachmentBlob(a.url));
      saveBlob(blob, a.fileName);
    } catch (e) {
      console.error(e);
      setFailed(true);
    } finally {
      setBusy(false);
    }
  }

  if (failed && !src) {
    return (
      <div className="overflow-hidden rounded-xl border border-line bg-surface">
        <div className="flex h-24 items-center justify-center gap-2 text-xs text-faint">
          <ImageOff className="h-4 w-4" />
          图片加载失败
        </div>
        <div className="border-t border-line px-3 py-1.5">
          <FileAttachmentRow a={a} />
        </div>
      </div>
    );
  }

  return (
    <button
      type="button"
      onClick={onDownload}
      title={`点击下载 ${a.fileName}`}
      className="block w-full overflow-hidden rounded-xl border border-line bg-surface text-left transition-colors hover:border-accent/50 active:scale-[0.99]"
    >
      <div className="flex max-h-72 min-h-24 items-center justify-center overflow-hidden bg-surface2/50">
        {src ? (
          <img src={src} alt={a.fileName} className="max-h-72 w-full object-contain" />
        ) : (
          <Loader2 className="h-5 w-5 animate-spin text-faint" />
        )}
      </div>
      <div className="flex items-center gap-2 border-t border-line px-3 py-2">
        <span className="min-w-0 flex-1">
          <span className="block truncate text-xs font-medium text-fg">{a.fileName || "图片"}</span>
          <span className="block text-[11px] text-faint">
            {[formatBytes(a.sizeBytes), "点击下载"].filter(Boolean).join(" · ")}
          </span>
        </span>
        {busy ? (
          <Loader2 className="h-4 w-4 shrink-0 animate-spin text-muted" />
        ) : (
          <Download className="h-4 w-4 shrink-0 text-muted" />
        )}
      </div>
    </button>
  );
}

/** 消息附件列表：一行一个，图片走大图预览卡，其余走文件行；点击即下载。 */
export function AttachmentList({
  attachments,
  alignEnd = false,
}: {
  attachments: AttachmentDto[];
  alignEnd?: boolean;
}) {
  if (!attachments?.length) return null;
  return (
    <div className={`mt-1.5 flex flex-col gap-1.5 ${alignEnd ? "items-end" : "items-stretch"} w-full`}>
      {attachments.map((a) => (
        <div key={`${a.index}:${a.fileName}`} className={`w-full ${alignEnd ? "max-w-[85%] md:max-w-[75%]" : "max-w-[min(100%,46rem)]"}`}>
          {a.isImage || a.mimeType?.startsWith("image/") ? (
            <ImageAttachmentCard a={a} />
          ) : (
            <FileAttachmentRow a={a} />
          )}
        </div>
      ))}
    </div>
  );
}