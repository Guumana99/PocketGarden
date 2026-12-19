"""Packs a finished shoot (build/promo/<id>/) as a raw package for the sns-media repo (no captions burnt in).

    python tools/promo_export.py T-001 --to ../sns-media       # -> <to>/raw/T-001/{body.mp4,[hook.mp4],shot.json}

The recorder only writes plain pictures and cues.json: captions, zoom, music and the ending are made later
by sns-media's tools/edit.sh, so nothing has to be switched off in the promo build.
shot.json = scenario name + cues (sounds) + the captions file (promo/captions/<id>.yaml) as "edit".
"""
import argparse
import json
import pathlib
import shutil
import subprocess
import sys

import yaml

ROOT = pathlib.Path(__file__).resolve().parent.parent


def encode(frames_dir, fps, out, crf=12):
    ffmpeg = shutil.which("ffmpeg")
    if not ffmpeg:
        import imageio_ffmpeg
        ffmpeg = imageio_ffmpeg.get_ffmpeg_exe()
    subprocess.run([ffmpeg, "-y", "-hide_banner", "-loglevel", "error", "-framerate", str(fps),
                    "-i", str(frames_dir / "frame_%05d.png"), "-c:v", "libx264", "-preset", "slow", "-crf", str(crf),
                    "-pix_fmt", "yuv420p", "-movflags", "+faststart", str(out)], check=True)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("id")
    ap.add_argument("--to", required=True, help="the sns-media checkout")
    ap.add_argument("--crf", type=int, default=12, help="x264 quality (GitHub refuses a file over 100 MB: raise it if body.mp4 gets near)")
    args = ap.parse_args()
    src = ROOT / "build/promo" / args.id
    cues = json.loads((src / "cues.json").read_text(encoding="utf-8"))
    script = yaml.safe_load((ROOT / "promo/scenarios" / f"{args.id}.yaml").read_text(encoding="utf-8"))
    cap_file = ROOT / "promo/captions" / f"{args.id}.yaml"
    edit = (yaml.safe_load(cap_file.read_text(encoding="utf-8")) or {}) if cap_file.exists() else {}
    out = pathlib.Path(args.to) / "raw" / args.id
    out.mkdir(parents=True, exist_ok=True)
    encode(src, cues["fps"], out / "body.mp4", args.crf)
    hook_cues = None
    (out / "hook.mp4").unlink(missing_ok=True)   # none left over from an earlier export
    hook_dir = src.with_name(args.id + "-hook")
    if (edit.get("hook") or {}).get("label", True) is False:
        if not hook_dir.exists():
            sys.exit(f"{hook_dir} missing: python tools/promo_shoot.py {args.id} --hook")
        encode(hook_dir, cues["fps"], out / "hook.mp4", args.crf)
        # The hook take has its own sounds: without them edit.py would lay the body's over the opening.
        hook_cues = json.loads((hook_dir / "cues.json").read_text(encoding="utf-8"))
    shot = {"id": args.id, "name": script.get("name") or "promo", "title": script.get("title"), "fps": cues["fps"],
            "hook_from_end": script.get("hook_from_end", 0.0), "bgm": script.get("bgm"),
            "bgm_start": script.get("bgm_start", 0.0), "cues": cues, "edit": edit}
    if hook_cues:
        shot["hook_cues"] = hook_cues
    (out / "shot.json").write_text(json.dumps(shot, ensure_ascii=False, indent=1), encoding="utf-8")
    print(f"packed {out} ({(out / 'body.mp4').stat().st_size / 1e6:.1f} MB)")


if __name__ == "__main__":
    main()
