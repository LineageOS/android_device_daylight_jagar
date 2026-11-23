#
# SPDX-FileCopyrightText: 2026 cloudgenius
# SPDX-License-Identifier: Apache-2.0
#

"""Fix the USB audio period size in audio.primary.mt6789.

Daylight's 32-bit MediaTek audio HAL reads the alsa_device_profile
min/max period sizes from struct offsets 0xbc/0xc0 in
AudioUSBCenter::prepareUsb, while vendor libalsautils.so stores them at
0xc0/0xc4. The HAL therefore clamps USB output periods to the device
minimum (11 frames, 16 after alignment), which underruns ~2x/s and
crackles.

This fixup rewrites the two load immediates so the HAL reads the min
period size from 0xc0 and the max period size from 0xc4.
"""

import hashlib
import struct

from extract_utils.fixups_blob import (
    BlobFixupCtx,
    File,
)

# (virtual address, original imm12, corrected imm12)
PATCHES = (
    (0xD6D9C, 0xBC, 0xC0),
    (0xD6DB0, 0xC0, 0xC4),
)

# Sanity pins for the current Daylight HAL build
ORIGINAL_SHA256 = 'b9add29ac10cf4513b26e8b5a7f90a0d06725d735b8df57beb6076e81524be40'
PATCHED_SHA256 = 'a71d4992187d92e7ccee80871d788a23fac38fe1e590d1e3f263d98a219dfd3a'


def load_offset(
    data: bytes,
    vaddr: int,
) -> int:
    e_phoff = struct.unpack_from('<I', data, 0x1C)[0]
    e_phnum = struct.unpack_from('<H', data, 0x2C)[0]

    for i in range(e_phnum):
        p_type, p_offset, p_vaddr, _, p_filesz, *_ = struct.unpack_from('<8I', data, e_phoff + i * 32)
        if p_type == 1 and p_vaddr <= vaddr < p_vaddr + p_filesz:
            return vaddr - p_vaddr + p_offset

    raise ValueError(f'{vaddr:#x} not in a LOAD segment')


def blob_fixup(
    ctx: BlobFixupCtx,
    file: File,
    file_path: str,
    *args,
    **kwargs,
):
    data = open(file_path, 'rb').read()
    digest = hashlib.sha256(data).hexdigest()

    if digest == PATCHED_SHA256:
        print(f'Blob already patched: {file_path}')
        return

    if digest != ORIGINAL_SHA256:
        raise ValueError(f'unexpected HAL sha256 {digest}; re-verify the patches and update the pins')

    elf = bytearray(data)

    for vaddr, old_imm, new_imm in PATCHES:
        offset = load_offset(elf, vaddr)
        word = struct.unpack_from('<I', elf, offset)[0]

        if word & 0xFFF != old_imm:
            raise ValueError(f'unexpected instruction {word:#010x} at {vaddr:#x}')

        struct.pack_into('<I', elf, offset, (word & ~0xFFF) | new_imm)
        print(f'{file_path}: {vaddr:#x} imm12 {old_imm:#x} -> {new_imm:#x}')

    if hashlib.sha256(bytes(elf)).hexdigest() != PATCHED_SHA256:
        raise ValueError('patched blob does not match the expected output')

    with open(file_path, 'wb') as f:
        f.write(bytes(elf))
